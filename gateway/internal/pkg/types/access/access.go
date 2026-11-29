package access

import (
	"strings"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/types"
)

// Level — уровень доступа к маршруту gateway.
type Level string

const (
	Undefined Level = "undefined"
	// Public — без аутентификации.
	Public Level = "public"
	// Private — требуется валидный access-токен.
	Private Level = "private"
	// Admin — требуется access-токен с ролью admin.
	Admin Level = "admin"
)

var allowed = map[Level]struct{}{
	Public:  {},
	Private: {},
	Admin:   {},
}

func Parse(value string) Level {
	l := Level(strings.ToLower(strings.TrimSpace(value)))
	if _, ok := allowed[l]; !ok {
		return Undefined
	}
	return l
}

func (l Level) String() string { return string(l) }

func (l Level) Validate() error {
	if _, ok := allowed[l]; ok {
		return nil
	}
	return types.ErrUnsupportedAccessLevel
}
