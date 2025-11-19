-- Sample templates for testing and demonstration

-- Email template
INSERT INTO templates (name, body, created_at, updated_at) 
VALUES ('email', 'hello <receiverName>, thanks <senderName>', NOW(), NOW())
ON DUPLICATE KEY UPDATE body=VALUES(body), updated_at=NOW();

-- SMS template
INSERT INTO templates (name, body, created_at, updated_at) 
VALUES ('sms', 'Your OTP is <otpCode>. Valid for <validityMinutes> minutes.', NOW(), NOW())
ON DUPLICATE KEY UPDATE body=VALUES(body), updated_at=NOW();

-- Notification template
INSERT INTO templates (name, body, created_at, updated_at) 
VALUES ('notification', 'Dear <userName>, your order <orderId> has been <status>.', NOW(), NOW())
ON DUPLICATE KEY UPDATE body=VALUES(body), updated_at=NOW();

