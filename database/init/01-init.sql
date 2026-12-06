-- Les user/password sont créés par l'image MariaDB (MYSQL_USER / MYSQL_PASSWORD).
CREATE DATABASE IF NOT EXISTS luxlov_auth;
CREATE DATABASE IF NOT EXISTS luxlov_matching;
CREATE DATABASE IF NOT EXISTS luxlov_messaging;
CREATE DATABASE IF NOT EXISTS luxlov_subscription;

GRANT ALL PRIVILEGES ON luxlov_auth.* TO 'luxlov_user'@'%';
GRANT ALL PRIVILEGES ON luxlov_matching.* TO 'luxlov_user'@'%';
GRANT ALL PRIVILEGES ON luxlov_messaging.* TO 'luxlov_user'@'%';
GRANT ALL PRIVILEGES ON luxlov_subscription.* TO 'luxlov_user'@'%';
FLUSH PRIVILEGES;
