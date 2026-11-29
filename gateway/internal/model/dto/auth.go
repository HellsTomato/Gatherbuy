package dto

import (
	"time"

	"github.com/google/uuid"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/types/role"
)

type Token struct {
	Payload string
}

type UserDataInToken struct {
	UserID    uuid.UUID
	Role      role.Role
	ExpiresAt time.Time
	IssuedAt  time.Time
}
