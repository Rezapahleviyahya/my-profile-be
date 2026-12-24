-- Initial CMS schema. Column names/types mirror the JPA entities, which in turn
-- mirror the frontend contract (my-profile-fe/src/lib/schemas.ts).

-- Profile (singleton row).
CREATE TABLE profile (
    id         VARCHAR(64) PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    headline   VARCHAR(255) NOT NULL,
    bio        TEXT NOT NULL,
    email      VARCHAR(320) NOT NULL,
    resume_url VARCHAR(2048)
);

CREATE TABLE profile_social (
    profile_id VARCHAR(64) NOT NULL REFERENCES profile (id) ON DELETE CASCADE,
    position   INT NOT NULL,
    platform   VARCHAR(255) NOT NULL,
    label      VARCHAR(255) NOT NULL,
    url        VARCHAR(2048) NOT NULL,
    PRIMARY KEY (profile_id, position)
);

-- Projects.
CREATE TABLE project (
    id          VARCHAR(64) PRIMARY KEY,
    slug        VARCHAR(255) NOT NULL UNIQUE,
    title       VARCHAR(255) NOT NULL,
    summary     TEXT NOT NULL,
    description TEXT NOT NULL,
    featured    BOOLEAN NOT NULL DEFAULT FALSE,
    -- Embedded coverImage (nullable).
    src         VARCHAR(2048),
    alt         VARCHAR(255),
    width       INT,
    height      INT
);

CREATE TABLE project_tag (
    project_id VARCHAR(64) NOT NULL REFERENCES project (id) ON DELETE CASCADE,
    position   INT NOT NULL,
    tag        VARCHAR(255),
    PRIMARY KEY (project_id, position)
);

CREATE TABLE project_link (
    project_id VARCHAR(64) NOT NULL REFERENCES project (id) ON DELETE CASCADE,
    position   INT NOT NULL,
    label      VARCHAR(255) NOT NULL,
    url        VARCHAR(2048) NOT NULL,
    PRIMARY KEY (project_id, position)
);

-- Experience.
CREATE TABLE experience (
    id          VARCHAR(64) PRIMARY KEY,
    role        VARCHAR(255) NOT NULL,
    company     VARCHAR(255) NOT NULL,
    start_date  VARCHAR(32) NOT NULL,
    end_date    VARCHAR(32),
    location    VARCHAR(255),
    description TEXT NOT NULL
);

CREATE TABLE experience_highlight (
    experience_id VARCHAR(64) NOT NULL REFERENCES experience (id) ON DELETE CASCADE,
    position      INT NOT NULL,
    highlight     TEXT,
    PRIMARY KEY (experience_id, position)
);

-- Skills.
CREATE TABLE skill (
    id       VARCHAR(64) PRIMARY KEY,
    name     VARCHAR(255) NOT NULL,
    category VARCHAR(255) NOT NULL,
    level    INT
);

-- Blog posts.
CREATE TABLE blog_post (
    id           VARCHAR(64) PRIMARY KEY,
    slug         VARCHAR(255) NOT NULL UNIQUE,
    title        VARCHAR(255) NOT NULL,
    excerpt      TEXT NOT NULL,
    content_html TEXT NOT NULL,
    published_at VARCHAR(64) NOT NULL,
    -- Embedded coverImage (nullable).
    src          VARCHAR(2048),
    alt          VARCHAR(255),
    width        INT,
    height       INT
);

CREATE TABLE blog_post_tag (
    post_id  VARCHAR(64) NOT NULL REFERENCES blog_post (id) ON DELETE CASCADE,
    position INT NOT NULL,
    tag      VARCHAR(255),
    PRIMARY KEY (post_id, position)
);
