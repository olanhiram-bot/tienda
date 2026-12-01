CREATE TABLE usuarios
(
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    nombre        VARCHAR(120) NOT NULL,
    rol           VARCHAR(20)  NOT NULL DEFAULT 'USER',
    creado_en     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE categorias
(
    id     BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL UNIQUE,
    slug   VARCHAR(140) NOT NULL UNIQUE
);

CREATE TABLE productos
(
    id             BIGSERIAL PRIMARY KEY,
    nombre         VARCHAR(200)   NOT NULL,
    descripcion    TEXT,
    precio         NUMERIC(12, 2) NOT NULL CHECK (precio >= 0),
    stock          INTEGER        NOT NULL DEFAULT 0 CHECK (stock >= 0),
    activo         BOOLEAN        NOT NULL DEFAULT TRUE,
    categoria_id   BIGINT REFERENCES categorias (id) ON DELETE SET NULL,
    creado_en      TIMESTAMPTZ    NOT NULL DEFAULT now(),
    actualizado_en TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_productos_categoria ON productos (categoria_id);
CREATE INDEX idx_productos_nombre ON productos (lower(nombre));
