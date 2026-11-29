package role

import (
	"encoding/json"
	"strings"

	"github.com/HellsTomato/Gatherbuy/gateway/internal/pkg/types"
)

// Backend roles are USER and ADMIN; Parse normalizes them for gateway use.
type Role string

const (
	Undefined Role = "undefined"
	User      Role = "user"
	Admin     Role = "admin"
)

var allowed = map[Role]struct{}{
	User:  {},
	Admin: {},
}

func Parse(value string) Role {
	r := Role(strings.ToLower(strings.TrimSpace(value)))
	if _, ok := allowed[r]; !ok {
		return Undefined
	}
	return r
}

func (r Role) String() string { return string(r) }

func (r Role) Validate() error {
	if _, ok := allowed[r]; ok {
		return nil
	}
	return types.ErrUnsupportedRole
}

func (r *Role) UnmarshalJSON(data []byte) error {
	var s string
	if err := json.Unmarshal(data, &s); err != nil {
		return err
	}
	*r = Parse(s)
	return r.Validate()
}
