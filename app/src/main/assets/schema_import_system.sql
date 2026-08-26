-- =============================================================================
-- ETHIOSPOT BUSINESS IMPORT & PROVENANCE DATABASE SCHEMA (SQL DDL)
-- =============================================================================
-- System: EthioSpot Local Directory & Multi-Source Ingestion Pipeline
-- Features: Foreign Key Provenance Chains, Deduplication & Claim Audit Trails
-- =============================================================================

-- 1. IMPORT JOBS TABLE
-- Tracks ingestion pipeline runs, provider rate-limiting, and cost metrics
CREATE TABLE IF NOT EXISTS import_jobs (
    id TEXT PRIMARY KEY NOT NULL,
    connector_id TEXT NOT NULL,
    source_name TEXT NOT NULL,
    source_type TEXT NOT NULL, -- 'OPEN_DATA', 'GOVERNMENT', 'OFFICIAL_API', 'PARTNER', 'BUSINESS_OWNER'
    status TEXT NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED'
    total_discovered INTEGER NOT NULL DEFAULT 0,
    accepted_count INTEGER NOT NULL DEFAULT 0,
    rejected_count INTEGER NOT NULL DEFAULT 0,
    duplicated_count INTEGER NOT NULL DEFAULT 0,
    needs_review_count INTEGER NOT NULL DEFAULT 0,
    started_at INTEGER NOT NULL,
    completed_at INTEGER,
    license_attribution TEXT NOT NULL DEFAULT 'Data © EthioSpot Public Directory',
    rate_limit_policy TEXT NOT NULL DEFAULT '1 req/sec max rate limit',
    estimated_api_cost TEXT NOT NULL DEFAULT '$0.00 / Open Dataset',
    error_log TEXT,
    created_at INTEGER NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_import_jobs_connector ON import_jobs(connector_id);
CREATE INDEX IF NOT EXISTS idx_import_jobs_status ON import_jobs(status);
CREATE INDEX IF NOT EXISTS idx_import_jobs_started_at ON import_jobs(started_at);

-- 2. BUSINESS SOURCES TABLE
-- Captures raw upstream source record provenance linked to an ingestion batch
CREATE TABLE IF NOT EXISTS business_sources (
    id TEXT PRIMARY KEY NOT NULL,
    job_id TEXT,
    source_name TEXT NOT NULL,
    source_type TEXT NOT NULL, -- 'OFFICIAL_API', 'OPEN_DATA', 'GOVERNMENT', 'BUSINESS_OWNER', 'PARTNER', 'LICENSED_DATASET'
    source_url TEXT,
    external_id TEXT, -- Upstream unique ID (e.g., OSM Node ID, Commercial Registry Reg No.)
    raw_payload TEXT, -- Original raw JSON / GeoJSON / payload string
    confidence_score INTEGER NOT NULL DEFAULT 85,
    license_or_usage_note TEXT NOT NULL DEFAULT 'ODbL 1.0 / Open Data',
    attribution TEXT NOT NULL DEFAULT 'Data © OpenStreetMap contributors',
    imported_at INTEGER NOT NULL,
    last_checked_at INTEGER NOT NULL,
    CONSTRAINT fk_source_job
        FOREIGN KEY (job_id)
        REFERENCES import_jobs(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_business_sources_job_id ON business_sources(job_id);
CREATE INDEX IF NOT EXISTS idx_business_sources_ext_lookup ON business_sources(source_type, external_id);
CREATE INDEX IF NOT EXISTS idx_business_sources_imported_at ON business_sources(imported_at);

-- 3. BUSINESSES TABLE
-- Canonical directory listings with foreign key provenance to raw source and import job
CREATE TABLE IF NOT EXISTS businesses (
    id TEXT PRIMARY KEY NOT NULL,
    primary_source_id TEXT,
    import_job_id TEXT,
    slug TEXT NOT NULL UNIQUE,
    name TEXT NOT NULL,
    canonical_name TEXT NOT NULL, -- Lowercase, punctuation-stripped for matching
    category TEXT NOT NULL,
    category_slug TEXT NOT NULL,
    subcategory TEXT,
    region TEXT NOT NULL DEFAULT 'Addis Ababa',
    zone TEXT,
    city TEXT NOT NULL DEFAULT 'Addis Ababa',
    sub_city TEXT DEFAULT 'Bole',
    woreda TEXT,
    neighborhood TEXT,
    address TEXT NOT NULL,
    lat REAL NOT NULL,
    lng REAL NOT NULL,
    phone TEXT NOT NULL, -- Standardized +251... format
    raw_phone TEXT,
    whatsapp TEXT,
    email TEXT,
    website TEXT NOT NULL DEFAULT '',
    tagline TEXT,
    description TEXT NOT NULL DEFAULT '',
    rating REAL NOT NULL DEFAULT 4.5,
    reviews_count INTEGER NOT NULL DEFAULT 0,
    price_level INTEGER NOT NULL DEFAULT 2,
    image_res INTEGER NOT NULL DEFAULT 0,
    image_url TEXT,
    photos_json TEXT,
    hours_json TEXT,
    social_links_json TEXT,
    payment_methods_json TEXT,
    amenities_json TEXT,
    tags_json TEXT,
    is_open_now INTEGER NOT NULL DEFAULT 1,
    is_featured INTEGER NOT NULL DEFAULT 0,
    is_verified INTEGER NOT NULL DEFAULT 0,
    status TEXT NOT NULL DEFAULT 'approved', -- 'discovered', 'pending_review', 'approved', 'rejected', 'verified', 'claimed'
    confidence_score INTEGER NOT NULL DEFAULT 85,
    owner_id TEXT,
    claimed_by_owner_id TEXT,
    data_freshness_status TEXT NOT NULL DEFAULT 'FRESH',
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL,
    last_verified_at INTEGER,
    last_source_check_at INTEGER,
    CONSTRAINT fk_business_source
        FOREIGN KEY (primary_source_id)
        REFERENCES business_sources(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT fk_business_job
        FOREIGN KEY (import_job_id)
        REFERENCES import_jobs(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_businesses_slug ON businesses(slug);
CREATE INDEX IF NOT EXISTS idx_businesses_canonical_name ON businesses(canonical_name);
CREATE INDEX IF NOT EXISTS idx_businesses_phone ON businesses(phone);
CREATE INDEX IF NOT EXISTS idx_businesses_category_slug ON businesses(category_slug);
CREATE INDEX IF NOT EXISTS idx_businesses_city_subcity ON businesses(city, sub_city);
CREATE INDEX IF NOT EXISTS idx_businesses_geo ON businesses(lat, lng);
CREATE INDEX IF NOT EXISTS idx_businesses_status ON businesses(status);
CREATE INDEX IF NOT EXISTS idx_businesses_source_id ON businesses(primary_source_id);
CREATE INDEX IF NOT EXISTS idx_businesses_job_id ON businesses(import_job_id);

-- 4. POSSIBLE DUPLICATES TABLE
-- Cross-source similarity matches and deduplication candidate pairs
CREATE TABLE IF NOT EXISTS possible_duplicates (
    id TEXT PRIMARY KEY NOT NULL,
    source_business_id TEXT NOT NULL,
    matched_business_id TEXT NOT NULL,
    import_source_id TEXT,
    similarity_score REAL NOT NULL, -- 0.00 to 1.00
    match_reasons_json TEXT NOT NULL, -- JSON array of criteria
    name_distance REAL NOT NULL DEFAULT 0.0,
    geo_distance_meters REAL NOT NULL DEFAULT 0.0,
    phone_matched INTEGER NOT NULL DEFAULT 0,
    resolution_status TEXT NOT NULL DEFAULT 'PENDING_REVIEW', -- 'PENDING_REVIEW', 'RESOLVED_MERGED', 'RESOLVED_DISTINCT', 'RESOLVED_REJECTED'
    resolved_by_user_id TEXT,
    resolution_notes TEXT,
    created_at INTEGER NOT NULL,
    resolved_at INTEGER,
    CONSTRAINT fk_dup_source_business
        FOREIGN KEY (source_business_id)
        REFERENCES businesses(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_dup_matched_business
        FOREIGN KEY (matched_business_id)
        REFERENCES businesses(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_dup_import_source
        FOREIGN KEY (import_source_id)
        REFERENCES business_sources(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT uq_dup_pair UNIQUE (source_business_id, matched_business_id)
);

CREATE INDEX IF NOT EXISTS idx_possible_duplicates_src ON possible_duplicates(source_business_id);
CREATE INDEX IF NOT EXISTS idx_possible_duplicates_match ON possible_duplicates(matched_business_id);
CREATE INDEX IF NOT EXISTS idx_possible_duplicates_status ON possible_duplicates(resolution_status);
CREATE INDEX IF NOT EXISTS idx_possible_duplicates_score ON possible_duplicates(similarity_score);

-- 5. VERIFICATION REQUESTS TABLE
-- Merchant claim applications, license document proof, and staff audit trails
CREATE TABLE IF NOT EXISTS verification_requests (
    id TEXT PRIMARY KEY NOT NULL,
    business_id TEXT NOT NULL,
    source_id TEXT,
    requester_user_id TEXT NOT NULL,
    claimant_name TEXT NOT NULL,
    claimant_phone TEXT NOT NULL,
    claimant_email TEXT NOT NULL,
    claimant_role TEXT NOT NULL DEFAULT 'OWNER', -- 'OWNER', 'GENERAL_MANAGER', 'MARKETING_DIRECTOR', 'AUTHORIZED_AGENT'
    document_type TEXT NOT NULL, -- 'TRADE_LICENSE_TIN', 'COMMERCIAL_REGISTRATION', 'LEASE_CONTRACT', 'NATIONAL_ID_KEBELE'
    document_number TEXT NOT NULL,
    document_image_uri TEXT,
    status TEXT NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'ADDITIONAL_INFO_REQUIRED'
    reviewer_id TEXT,
    reviewer_notes TEXT,
    rejection_reason TEXT,
    submitted_at INTEGER NOT NULL,
    reviewed_at INTEGER,
    CONSTRAINT fk_verification_business
        FOREIGN KEY (business_id)
        REFERENCES businesses(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_verification_source
        FOREIGN KEY (source_id)
        REFERENCES business_sources(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_verification_business_id ON verification_requests(business_id);
CREATE INDEX IF NOT EXISTS idx_verification_source_id ON verification_requests(source_id);
CREATE INDEX IF NOT EXISTS idx_verification_user_id ON verification_requests(requester_user_id);
CREATE INDEX IF NOT EXISTS idx_verification_status ON verification_requests(status);
