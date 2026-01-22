CREATE TABLE requirement_images (
    id BIGSERIAL PRIMARY KEY,
    image_id VARCHAR(100) NOT NULL UNIQUE,
    file_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    requirement_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_requirement_images_requirement
        FOREIGN KEY (requirement_id) REFERENCES requirements(id)
);
