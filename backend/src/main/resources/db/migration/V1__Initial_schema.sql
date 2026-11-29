-- V1__Initial_schema.sql
-- Create users table
CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_username ON users(username);

-- Create group_purchases table
CREATE TABLE group_purchases (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    product_name VARCHAR(255) NOT NULL,
    product_image_url VARCHAR(1000),
    product_url VARCHAR(1000),
    price_per_participant NUMERIC(19, 2) NOT NULL CHECK (price_per_participant > 0),
    currency_code VARCHAR(3) NOT NULL DEFAULT 'USD',
    min_participants INTEGER NOT NULL CHECK (min_participants > 0),
    max_participants INTEGER NOT NULL CHECK (max_participants >= min_participants),
    status VARCHAR(20) NOT NULL,
    creator_id UUID NOT NULL,
    deadline TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_purchases_creator FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE INDEX idx_purchases_creator_id ON group_purchases(creator_id);
CREATE INDEX idx_purchases_status ON group_purchases(status);
CREATE INDEX idx_purchases_deadline ON group_purchases(deadline);
CREATE INDEX idx_purchases_created_at ON group_purchases(created_at DESC);

-- Create purchase_participants table
CREATE TABLE purchase_participants (
    id UUID PRIMARY KEY,
    purchase_id UUID NOT NULL,
    user_id UUID NOT NULL,
    joined_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_purchase_user UNIQUE (purchase_id, user_id),
    CONSTRAINT fk_participants_purchase FOREIGN KEY (purchase_id) REFERENCES group_purchases(id) ON DELETE CASCADE,
    CONSTRAINT fk_participants_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_participants_purchase_id ON purchase_participants(purchase_id);
CREATE INDEX idx_participants_user_id ON purchase_participants(user_id);

-- Create notifications table
CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    related_purchase_id UUID,
    is_read BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_notifications_purchase FOREIGN KEY (related_purchase_id) REFERENCES group_purchases(id) ON DELETE SET NULL
);

CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_is_read ON notifications(is_read);
CREATE INDEX idx_notifications_created_at ON notifications(created_at DESC);
