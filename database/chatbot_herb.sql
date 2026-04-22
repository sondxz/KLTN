-- =============================================
-- Database: chatbot_duoclieu
-- PostgreSQL + pgvector
-- =============================================

-- Kích hoạt extension pgvector
CREATE EXTENSION IF NOT EXISTS vector;

-- =============================================
-- Bảng roles
-- =============================================
CREATE TABLE IF NOT EXISTS roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- Bảng users
-- =============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NULL,
    full_name VARCHAR(100),
    enabled BOOLEAN DEFAULT TRUE,
    email_verified BOOLEAN DEFAULT FALSE,
    avatar_url VARCHAR(500),
    provider VARCHAR(20) DEFAULT 'LOCAL',
    provider_account_id VARCHAR(150),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_users_username ON users (username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users (email);

-- =============================================
-- Bảng user_roles (Many-to-Many)
-- =============================================
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- =============================================
-- Bảng herbs (Cây dược liệu)
-- =============================================
CREATE TABLE IF NOT EXISTS herbs (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    scientific_name VARCHAR(200),
    genus VARCHAR(100),
    family VARCHAR(100),
    description TEXT,
    usages TEXT,
    indication TEXT,
    contraindication TEXT,
    parts_used TEXT,
    distribution TEXT,
    preparation TEXT,
    side_effects TEXT,
    image_url VARCHAR(500),
    source_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_herbs_name ON herbs (name);

-- =============================================
-- Bảng herb_embeddings (Vector embeddings - pgvector)
-- =============================================
CREATE TABLE IF NOT EXISTS herb_embeddings (
    id BIGSERIAL PRIMARY KEY,
    herb_id BIGINT NOT NULL,
    chunk_text TEXT NOT NULL,
    embedding vector(1024),
    model VARCHAR(50),
    chunk_index INT DEFAULT 0,
    metadata JSONB DEFAULT '{}',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_herb_embedding_herb FOREIGN KEY (herb_id) REFERENCES herbs(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_herb_embeddings_herb_id ON herb_embeddings (herb_id);

-- Tạo HNSW index cho tìm kiếm cosine similarity nhanh
CREATE INDEX IF NOT EXISTS idx_herb_embeddings_vector ON herb_embeddings
    USING hnsw (embedding vector_cosine_ops);

-- =============================================
-- Bảng conversations (Cuộc hội thoại) + Soft Delete
-- =============================================
CREATE TABLE IF NOT EXISTS conversations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200),
    deleted_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_conversation_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_conversations_user ON conversations (user_id);

-- =============================================
-- Bảng chat_history (Tin nhắn) + ENUM role + Soft Delete
-- =============================================
CREATE TABLE IF NOT EXISTS chat_history (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'ASSISTANT', 'SYSTEM')),
    message TEXT NOT NULL,
    token_count INT DEFAULT 0,
    deleted_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chat_history_conversation FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_chat_history_conversation_id ON chat_history (conversation_id);
CREATE INDEX IF NOT EXISTS idx_chat_history_created_at ON chat_history (created_at);

-- =============================================
-- Bảng refresh_tokens
-- =============================================
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(500) NOT NULL UNIQUE,
    expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_refresh_tokens_token ON refresh_tokens (token);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user_id ON refresh_tokens (user_id);

-- =============================================
-- Bảng password_reset_tokens
-- =============================================
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    expiry_date TIMESTAMP NOT NULL,
    used_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_prt_token ON password_reset_tokens (token);
CREATE INDEX IF NOT EXISTS idx_prt_user_id ON password_reset_tokens (user_id);

-- =============================================
-- Trigger: tự cập nhật conversations.updated_at
-- khi có tin nhắn mới trong chat_history
-- =============================================
CREATE OR REPLACE FUNCTION update_conversation_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE conversations
    SET updated_at = CURRENT_TIMESTAMP
    WHERE id = NEW.conversation_id;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE TRIGGER trg_chat_updates_conversation
    AFTER INSERT ON chat_history
    FOR EACH ROW
    EXECUTE FUNCTION update_conversation_timestamp();

-- =============================================
-- Seed Data: Roles
-- =============================================
INSERT INTO roles (name)
VALUES ('ROLE_USER'), ('ROLE_ADMIN')
ON CONFLICT (name) DO NOTHING;

-- =============================================
-- Seed Data: Admin User (password: admin123)
-- BCrypt hash of 'admin123'
-- =============================================
INSERT INTO users (username, email, password, full_name, enabled, email_verified, provider)
VALUES ('admin', 'admin@duoclieu.vn',
        '$2a$10$dXpoG6mW2u2c1O5HNu.oTOpgAxCdoW0c0ln.ukVpQ5mxGqi4l81f2',
        'Quản trị viên', TRUE, TRUE, 'LOCAL')
ON CONFLICT (username) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
ON CONFLICT DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ROLE_USER'
ON CONFLICT DO NOTHING;

-- =============================================
-- Seed Data: Cây dược liệu mẫu
-- =============================================
INSERT INTO herbs (name, scientific_name, family, description, usages, preparation, side_effects, image_url, source_url) VALUES
('Nghệ vàng', 'Curcuma longa', 'Zingiberaceae (Họ Gừng)',
 'Nghệ vàng là cây thảo sống lâu năm, cao 0.6-1m. Thân rễ to, phân nhánh, hình trụ, màu vàng cam đậm bên trong. Lá hình thuôn dài, dài 30-40cm, rộng 8-12cm.',
 'Chữa đau dạ dày, viêm loét dạ dày tá tràng. Hỗ trợ điều trị viêm gan, xơ gan. Làm lành vết thương, chống viêm. Tăng cường miễn dịch, chống oxy hóa.',
 'Bột nghệ 2-4g/ngày, pha với mật ong uống trước bữa ăn. Tinh bột nghệ nano: 1-2g/ngày. Nghệ tươi giã nát đắp ngoài da trị vết thương.',
 'Không dùng cho người bị sỏi mật, tắc ống mật. Phụ nữ mang thai không nên dùng liều cao. Có thể gây kích ứng dạ dày khi dùng quá liều.',
 '/images/herbs/nghe-vang.jpg', 'https://vi.wikipedia.org/wiki/Ngh%E1%BB%87'),

('Gừng', 'Zingiber officinale', 'Zingiberaceae (Họ Gừng)',
 'Gừng là cây thảo sống lâu năm, thân rễ nạc, phân nhánh. Lá mọc so le, hình mác thuôn. Cây cao 40-80cm.',
 'Chữa cảm lạnh, ho, đau họng. Hỗ trợ tiêu hóa, chống buồn nôn. Giảm đau nhức xương khớp. Tăng cường tuần hoàn máu.',
 'Trà gừng: Gừng tươi 3-5 lát hãm nước sôi. Gừng ngâm mật ong: Gừng thái lát ngâm mật ong 7 ngày. Nước gừng ấm uống mỗi sáng.',
 'Không dùng cho người bị xuất huyết. Phụ nữ mang thai dùng lượng vừa phải. Người bị sỏi mật nên thận trọng.',
 '/images/herbs/gung.jpg', 'https://vi.wikipedia.org/wiki/G%E1%BB%ABng'),

('Đinh lăng', 'Polyscias fruticosa', 'Araliaceae (Họ Ngũ gia bì)',
 'Đinh lăng là cây nhỏ, cao 0.8-1.5m. Lá kép lông chim 3 lần, lá chét có răng cưa. Rễ củ nạc, vỏ ngoài màu trắng xám.',
 'Bồi bổ sức khỏe, tăng cường thể lực. Chữa suy nhược cơ thể. Tăng cường trí nhớ, chống stress. Lợi sữa cho phụ nữ sau sinh.',
 'Rễ đinh lăng thái lát phơi khô, sắc uống 10-15g/ngày. Ngâm rượu: 100g rễ khô ngâm 1 lít rượu trong 1 tháng. Lá tươi nấu nước uống.',
 'Không dùng quá liều vì có thể gây mệt mỏi. Phụ nữ mang thai nên tham khảo ý kiến bác sĩ. Trẻ em dưới 5 tuổi không nên dùng.',
 '/images/herbs/dinh-lang.jpg', 'https://vi.wikipedia.org/wiki/%C4%90inh_l%C4%83ng'),

('Atiso', 'Cynara scolymus', 'Asteraceae (Họ Cúc)',
 'Atiso là cây thảo lớn, cao 1-1.5m. Lá to, xẻ thùy sâu, mặt dưới có lông trắng. Hoa hình đầu lớn, màu tím.',
 'Bảo vệ và phục hồi chức năng gan. Hạ cholesterol trong máu. Lợi tiểu, thanh nhiệt. Hỗ trợ tiêu hóa.',
 'Trà atiso: Hoa hoặc lá khô 5-10g hãm nước sôi. Cao atiso: 1-2 thìa cà phê pha nước ấm. Nấu canh với xương heo.',
 'Người bị dị ứng họ Cúc không nên dùng. Người bị tắc ống mật nên tránh. Có thể gây đầy hơi ở một số người.',
 '/images/herbs/atiso.jpg', 'https://vi.wikipedia.org/wiki/Atis%C3%B4'),

('Sâm Ngọc Linh', 'Panax vietnamensis', 'Araliaceae (Họ Ngũ gia bì)',
 'Sâm Ngọc Linh là loại sâm quý hiếm đặc hữu của Việt Nam, mọc ở độ cao 1200-2100m tại núi Ngọc Linh. Thân rễ nạc, phân đốt, dài 5-20cm.',
 'Tăng cường sức đề kháng và miễn dịch. Chống stress, chống mệt mỏi. Hỗ trợ điều trị ung thư. Bảo vệ gan, chống oxy hóa mạnh.',
 'Ngâm rượu: 100g sâm tươi ngâm 2-3 lít rượu trắng trong 3 tháng. Hãm trà: 3-5 lát sâm khô hãm nước sôi. Nhai trực tiếp 1-2 lát/ngày.',
 'Giá thành rất cao, dễ bị làm giả. Không dùng cho trẻ em dưới 12 tuổi. Người bị cao huyết áp nặng nên thận trọng.',
 '/images/herbs/sam-ngoc-linh.jpg', 'https://vi.wikipedia.org/wiki/S%C3%A2m_Ng%E1%BB%8Dc_Linh'),

('Bạc hà', 'Mentha arvensis', 'Lamiaceae (Họ Hoa môi)',
 'Bạc hà là cây thảo sống lâu năm, cao 30-60cm. Thân vuông, phân nhánh. Lá mọc đối, hình bầu dục hoặc hình trứng, có răng cưa. Cây có mùi thơm đặc trưng.',
 'Chữa cảm mạo, đau đầu, nghẹt mũi. Hỗ trợ tiêu hóa, giảm đầy hơi. Sát trùng, chống viêm. Giảm đau nhức cơ bắp.',
 'Trà bạc hà: 5-10 lá tươi hãm nước sôi uống. Tinh dầu bạc hà: Xoa bóp ngoài da hoặc xông hơi. Dầu gió bạc hà bôi thái dương giảm đau đầu.',
 'Không dùng cho trẻ em dưới 2 tuổi. Người bị trào ngược dạ dày nên hạn chế. Tinh dầu bạc hà nguyên chất có thể gây kích ứng da.',
 '/images/herbs/bac-ha.jpg', 'https://vi.wikipedia.org/wiki/B%E1%BA%A1c_h%C3%A0_nam'),

('Hoa cúc', 'Chrysanthemum morifolium', 'Asteraceae (Họ Cúc)',
 'Hoa cúc là cây thảo sống lâu năm, cao 60-150cm. Lá mọc so le, xẻ thùy lông chim. Hoa hình đầu, đường kính 2-5cm, có nhiều màu sắc.',
 'Thanh nhiệt, giải độc. Hạ huyết áp. Sáng mắt, giảm mỏi mắt. Chống viêm, kháng khuẩn. Giải cảm phong nhiệt.',
 'Trà hoa cúc: 3-5 bông khô hãm nước sôi, thêm mật ong. Kết hợp với kỷ tử để sáng mắt. Đắp ngoài da để giảm viêm.',
 'Người bị dị ứng phấn hoa nên thận trọng. Phụ nữ mang thai nên hỏi ý kiến bác sĩ. Không uống quá nhiều có thể gây lạnh bụng.',
 '/images/herbs/hoa-cuc.jpg', 'https://vi.wikipedia.org/wiki/C%C3%BAc_m%C3%A2m_x%C3%B4i'),

('Tỏi', 'Allium sativum', 'Amaryllidaceae (Họ Hành)',
 'Tỏi là cây thảo sống hằng năm hoặc hai năm, cao 30-60cm. Củ gồm nhiều tép bao bọc bởi vỏ mỏng. Lá dẹt, dài, hình dải.',
 'Kháng khuẩn, kháng virus mạnh. Hạ cholesterol, bảo vệ tim mạch. Tăng cường miễn dịch. Hỗ trợ phòng chống ung thư. Hạ huyết áp.',
 'Ăn sống 2-3 tép/ngày. Tỏi ngâm mật ong: Tỏi bóc vỏ ngâm mật ong 1 tháng. Tỏi đen: Lên men ở nhiệt độ cao trong 30-45 ngày.',
 'Ăn quá nhiều gây kích ứng dạ dày. Người bị rối loạn đông máu nên thận trọng. Có thể tương tác với thuốc chống đông.',
 '/images/herbs/toi.jpg', 'https://vi.wikipedia.org/wiki/T%E1%BB%8Fi'),

('Trà xanh', 'Camellia sinensis', 'Theaceae (Họ Chè)',
 'Trà xanh là cây bụi hoặc cây nhỏ thường xanh, cao 1-3m (có thể đến 10m nếu không cắt tỉa). Lá đơn, mọc so le, hình bầu dục, mép có răng cưa nhỏ.',
 'Chống oxy hóa mạnh nhờ catechin. Tăng cường trao đổi chất, hỗ trợ giảm cân. Bảo vệ tim mạch. Cải thiện chức năng não bộ. Phòng ngừa ung thư.',
 'Trà xanh pha nước nóng 70-80°C, hãm 2-3 phút. Uống 3-5 tách/ngày. Bột matcha: 1-2g pha nước ấm. Không uống trà khi đói.',
 'Chứa caffeine, có thể gây mất ngủ nếu uống buổi tối. Không uống khi đói gây buồn nôn. Tannin ảnh hưởng hấp thu sắt.',
 '/images/herbs/tra-xanh.jpg', 'https://vi.wikipedia.org/wiki/Tr%C3%A0_(th%E1%BB%B1c_v%E1%BA%ADt)');
