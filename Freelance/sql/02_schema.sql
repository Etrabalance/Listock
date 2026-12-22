BEGIN;
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE users (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    login varchar(30) UNIQUE NOT NULL CHECK (length(trim(login)) >= 3),
    password_hash text NOT NULL,
    name varchar(60) NOT NULL CHECK (trim(name) <> ''),
    role text NOT NULL CHECK (role IN ('ADMIN', 'CLIENT', 'WORKER')),
    CHECK ((role = 'ADMIN') = (login = 'Admin')),
    UNIQUE (id, role)
);
CREATE UNIQUE INDEX login_lower ON users(lower(login));

CREATE TABLE jobs (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    client_id integer NOT NULL,
    worker_id integer,
    client_role text GENERATED ALWAYS AS ('CLIENT'::text) STORED,
    worker_role text GENERATED ALWAYS AS ('WORKER'::text) STORED,
    FOREIGN KEY (client_id, client_role) REFERENCES users(id, role),
    FOREIGN KEY (worker_id, worker_role) REFERENCES users(id, role),
    title varchar(90) NOT NULL CHECK (trim(title) <> ''),
    category varchar(35) NOT NULL CHECK (trim(category) <> ''),
    description varchar(1500) NOT NULL CHECK (trim(description) <> ''),
    budget integer NOT NULL CHECK (budget > 0),
    status text NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','ACTIVE','DONE')),
    CHECK ((worker_id IS NULL) = (status = 'OPEN')),
    version integer NOT NULL DEFAULT 0
);
COMMIT;
