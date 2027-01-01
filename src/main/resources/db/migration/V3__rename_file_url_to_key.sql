ALTER TABLE goal_verification_photos RENAME COLUMN image_url TO image_key;
ALTER TABLE chat_messages RENAME COLUMN image_url TO image_key;
ALTER TABLE chat_messages RENAME COLUMN audio_url TO audio_key;
