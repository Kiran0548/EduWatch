-- Odisha Technical Universities and Colleges Expansion
-- Adding missing major government technical institutions

-- 1. Insert New Unitary Technical Universities
INSERT INTO universities (id, state_id, name, code, address, created_at, updated_at)
VALUES
    -- Odisha University of Technology and Research (formerly CET), Bhubaneswar, Khordha
    ('71000000-0000-0000-0000-000000000036', 'f8f44983-9a24-4b82-bf40-830bfa889504', 'Odisha University of Technology and Research', 'OUTR', 'Ghatikia, Bhubaneswar, Khordha, Odisha 751029', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 2. Insert Colleges / Campuses

-- OUTR Campus (Khordha District)
INSERT INTO colleges (id, university_id, district_id, name, code, address, created_at, updated_at)
VALUES
    ('83000000-0000-0000-0000-000000000127', '71000000-0000-0000-0000-000000000036', '4accb105-f9e0-47dd-89e7-72a66cb88b94', 'OUTR Main Campus', 'OUTR-MAIN', 'Ghatikia, Bhubaneswar, Khordha, Odisha', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- BPUT Professional and Technical Colleges

-- IMIT Cuttack (Cuttack District)
INSERT INTO colleges (id, university_id, district_id, name, code, address, created_at, updated_at)
VALUES
    ('83000000-0000-0000-0000-000000000128', '71000000-0000-0000-0000-000000000002', 'e08f5351-574c-4420-8a72-fce4b1edc868', 'Institute of Management and Information Technology', 'BPUT-IMIT', 'Matha Sahi, Tulsipur, Cuttack, Odisha', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- PMEC Berhampur (Ganjam District)
INSERT INTO colleges (id, university_id, district_id, name, code, address, created_at, updated_at)
VALUES
    ('83000000-0000-0000-0000-000000000129', '71000000-0000-0000-0000-000000000002', 'b6b6b7e6-1548-4e88-936a-daecb34df515', 'Parala Maharaja Engineering College', 'BPUT-PMEC', 'Sitalapalli, Berhampur, Ganjam, Odisha', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- GCE Keonjhar (Kendujhar District)
INSERT INTO colleges (id, university_id, district_id, name, code, address, created_at, updated_at)
VALUES
    ('83000000-0000-0000-0000-000000000130', '71000000-0000-0000-0000-000000000002', '5b68c08f-173e-454e-a5d6-559bb3381f13', 'Government College of Engineering, Keonjhar', 'BPUT-GCEKJR', 'Jamunalia, Old Town, Keonjhar, Odisha', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- GCE Kalahandi (Kalahandi District)
INSERT INTO colleges (id, university_id, district_id, name, code, address, created_at, updated_at)
VALUES
    ('83000000-0000-0000-0000-000000000131', '71000000-0000-0000-0000-000000000002', 'd8dd8602-8f90-4b71-8a94-6bf4986a8a39', 'Government College of Engineering, Kalahandi', 'BPUT-GCEK', 'Bandopala, Bhawanipatna, Kalahandi, Odisha', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
