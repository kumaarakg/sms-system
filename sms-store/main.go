package main

import (
	"context"
	"encoding/json"
	"log"
	"net/http"
	"os"
	"time"

	"github.com/gorilla/mux"
	"github.com/segmentio/kafka-go"
	"go.mongodb.org/mongo-driver/bson"
	"go.mongodb.org/mongo-driver/mongo"
	"go.mongodb.org/mongo-driver/mongo/options"
)

var (
	mongoClient  *mongo.Client
	messagesColl *mongo.Collection
)

func main() {
	// ---- 1. Mongo connection ----
	ctx, cancel := context.WithTimeout(context.Background(), 10*time.Second)
	defer cancel()

	mongoURI := getEnv("MONGO_URI", "mongodb://localhost:27017")
	client, err := mongo.Connect(ctx, options.Client().ApplyURI(mongoURI))
	if err != nil {
		log.Fatalf("failed to connect to Mongo: %v", err)
	}

	if err := client.Ping(ctx, nil); err != nil {
		log.Fatalf("failed to ping Mongo: %v", err)
	}

	mongoClient = client
	db := client.Database("smsdb")
	messagesColl = db.Collection("messages")

	log.Println("Connected to MongoDB at", mongoURI)

	// ---- 2. Start Kafka consumer in background ----
	consumerCtx, consumerCancel := context.WithCancel(context.Background())
	defer consumerCancel()
	go startKafkaConsumer(consumerCtx)

	// ---- 3. HTTP router ----
	r := mux.NewRouter()

	r.HandleFunc("/health", healthHandler).Methods("GET")
	r.HandleFunc("/v1/user/{userId}/messages", getUserMessagesHandler).Methods("GET")

	addr := ":8081"
	log.Println("Starting sms-store HTTP server on", addr)
	if err := http.ListenAndServe(addr, r); err != nil {
		log.Fatalf("http server error: %v", err)
	}
}

func getEnv(key, def string) string {
	if val := os.Getenv(key); val != "" {
		return val
	}
	return def
}

// ---- HTTP handlers ----

func healthHandler(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Content-Type", "application/json")
	_ = json.NewEncoder(w).Encode(map[string]string{
		"status": "ok",
	})
}

func getUserMessagesHandler(w http.ResponseWriter, r *http.Request) {
	vars := mux.Vars(r)
	userID := vars["userId"]

	ctx, cancel := context.WithTimeout(r.Context(), 5*time.Second)
	defer cancel()

	filter := bson.M{"user_id": userID}

	cursor, err := messagesColl.Find(ctx, filter)
	if err != nil {
		http.Error(w, "failed to query Mongo", http.StatusInternalServerError)
		return
	}
	defer cursor.Close(ctx)

	results := []SmsEvent{}
	for cursor.Next(ctx) {
		var evt SmsEvent
		if err := cursor.Decode(&evt); err != nil {
			log.Printf("failed to decode document: %v", err)
			continue
		}
		results = append(results, evt)
	}

	if err := cursor.Err(); err != nil {
		http.Error(w, "error iterating cursor", http.StatusInternalServerError)
		return
	}

	w.Header().Set("Content-Type", "application/json")
	if err := json.NewEncoder(w).Encode(results); err != nil {
		log.Printf("failed to encode response: %v", err)
	}
}

// ---- Kafka consumer ----

func startKafkaConsumer(ctx context.Context) {
	broker := getEnv("KAFKA_BROKER", "localhost:29092")
	topic := getEnv("KAFKA_TOPIC", "sms_events")
	groupID := getEnv("KAFKA_GROUP_ID", "sms-store-group")

	r := kafka.NewReader(kafka.ReaderConfig{
		Brokers:  []string{broker},
		GroupID:  groupID,
		Topic:    topic,
		MinBytes: 1,
		MaxBytes: 10e6,
	})

	log.Printf("Kafka consumer started. Broker=%s Topic=%s GroupID=%s", broker, topic, groupID)

	for {
		m, err := r.ReadMessage(ctx)
		if err != nil {
			if ctx.Err() != nil {
				log.Println("Kafka consumer context cancelled, stopping")
				_ = r.Close()
				return
			}
			log.Printf("error reading from kafka: %v", err)
			continue
		}

		var payload map[string]string
		if err := json.Unmarshal(m.Value, &payload); err != nil {
			log.Printf("failed to unmarshal message: %v, raw=%s", err, string(m.Value))
			continue
		}

		evt := SmsEvent{
			UserID:          payload["userId"],
			PhoneNumber:     payload["phoneNumber"],
			Message:         payload["message"],
			Status:          payload["status"],
			VendorStatus:    payload["vendorStatus"],
			VendorMessageID: payload["vendorMessageId"],
		}

		createdAtStr := payload["createdAt"]
		if createdAtStr != "" {
			// Instant.now().toString() is RFC3339-ish
			if t, err := time.Parse(time.RFC3339Nano, createdAtStr); err == nil {
				evt.CreatedAt = t
			} else {
				log.Printf("failed to parse createdAt=%s: %v, using now", createdAtStr, err)
				evt.CreatedAt = time.Now()
			}
		} else {
			evt.CreatedAt = time.Now()
		}

		if _, err := messagesColl.InsertOne(ctx, evt); err != nil {
			log.Printf("failed to insert into Mongo: %v", err)
			continue
		}

		log.Printf("stored event for userId=%s, offset=%d", evt.UserID, m.Offset)
	}
}
