CREATE TABLE documents (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE document_versions (
    id BIGSERIAL PRIMARY KEY,
    document_id BIGINT NOT NULL,
    version_label VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    locked_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_document_versions_document
        FOREIGN KEY (document_id) REFERENCES documents(id),
    CONSTRAINT uk_document_versions_document_version
        UNIQUE (document_id, version_label)
);

CREATE TABLE requirements (
    id BIGSERIAL PRIMARY KEY,
    document_version_id BIGINT NOT NULL,
    requirement_uid VARCHAR(100) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description_plain TEXT,
    description_rich TEXT,
    type VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_requirements_document_version
        FOREIGN KEY (document_version_id) REFERENCES document_versions(id),
    CONSTRAINT uk_requirements_version_uid
        UNIQUE (document_version_id, requirement_uid)
);

CREATE TABLE requirement_relations (
    id BIGSERIAL PRIMARY KEY,
    from_requirement_id BIGINT NOT NULL,
    to_requirement_id BIGINT NOT NULL,
    relation_type VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    deleted_at TIMESTAMP NULL,
    CONSTRAINT fk_requirement_relations_from
        FOREIGN KEY (from_requirement_id) REFERENCES requirements(id),
    CONSTRAINT fk_requirement_relations_to
        FOREIGN KEY (to_requirement_id) REFERENCES requirements(id),
    CONSTRAINT uk_requirement_relations_unique
        UNIQUE (from_requirement_id, to_requirement_id, relation_type)
);

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE groups (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE user_groups (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    group_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_user_groups_user
        FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_user_groups_group
        FOREIGN KEY (group_id) REFERENCES groups(id),
    CONSTRAINT uk_user_groups_unique
        UNIQUE (user_id, group_id)
);

CREATE TABLE requirement_histories (
    id BIGSERIAL PRIMARY KEY,
    requirement_id BIGINT NOT NULL,
    snapshot_json TEXT NOT NULL,
    changed_fields_json TEXT,
    change_type VARCHAR(20) NOT NULL,
    changed_by_user_id BIGINT NULL,
    changed_at TIMESTAMP NOT NULL,
    mutable_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_requirement_histories_requirement
        FOREIGN KEY (requirement_id) REFERENCES requirements(id),
    CONSTRAINT fk_requirement_histories_changed_by
        FOREIGN KEY (changed_by_user_id) REFERENCES users(id)
);

CREATE TABLE requirement_traces (
    id BIGSERIAL PRIMARY KEY,
    requirement_id BIGINT NOT NULL,
    commit_id VARCHAR(100) NOT NULL,
    commit_message TEXT,
    changed_files_json TEXT,
    trace_type VARCHAR(20) NOT NULL,
    created_by_user_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    approved_by_user_id BIGINT NULL,
    approved_at TIMESTAMP NULL,
    CONSTRAINT fk_requirement_traces_requirement
        FOREIGN KEY (requirement_id) REFERENCES requirements(id),
    CONSTRAINT fk_requirement_traces_created_by
        FOREIGN KEY (created_by_user_id) REFERENCES users(id),
    CONSTRAINT fk_requirement_traces_approved_by
        FOREIGN KEY (approved_by_user_id) REFERENCES users(id)
);
