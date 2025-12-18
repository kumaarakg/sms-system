package main

import "time"

type SmsEvent struct {
	UserID          string    `bson:"user_id" json:"user_id"`
	PhoneNumber     string    `bson:"phone_number" json:"phone_number"`
	Message         string    `bson:"message" json:"message"`
	Status          string    `bson:"status" json:"status"`
	VendorStatus    string    `bson:"vendor_status" json:"vendor_status"`
	VendorMessageID string    `bson:"vendor_message_id" json:"vendor_message_id"`
	CreatedAt       time.Time `bson:"created_at" json:"created_at"`
}
