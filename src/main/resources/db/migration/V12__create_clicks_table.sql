CREATE TABLE affiliate_clicks (
                                  click_id VARCHAR(36) PRIMARY KEY,

                                  hashed_ip VARCHAR(64) NOT NULL,

                                  participation_id BIGINT NOT NULL,

                                  billable BOOLEAN NOT NULL DEFAULT TRUE,

                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                  CONSTRAINT fk_click_participation
                                      FOREIGN KEY (participation_id)
                                          REFERENCES affiliate_participations(id)
);