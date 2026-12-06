ALTER table profile_profiles
ADD COLUMN password VARCHAR(255) NOT NULL ;


CREATE TABLE profile_admin (
                               id BIGINT PRIMARY KEY,

                               CONSTRAINT fk_admin_profile
                                   FOREIGN KEY (id) REFERENCES profile_profiles(id)
);

