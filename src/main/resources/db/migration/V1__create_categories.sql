-- =============================================
-- V1__create_categories.sql
-- =============================================

CREATE TABLE categories (

    id          UUID            NOT NULL DEFAULT gen_random_uuid(),
    name        VARCHAR(100)    NOT NULL,
    slug        VARCHAR(100)    NOT NULL,
    description TEXT,
    is_active   BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_categories PRIMARY KEY (id),
    CONSTRAINT uk_category_slug UNIQUE (slug),
    CONSTRAINT chk_category_name_not_empty CHECK (name <> '')
);

CREATE INDEX idx_category_slug   ON categories(slug);
CREATE INDEX idx_category_active ON categories(is_active) WHERE is_active = TRUE;