CREATE ROLE keycloak_user LOGIN PASSWORD '123456';
CREATE ROLE cadenzaflow_user LOGIN PASSWORD '123456';
CREATE ROLE example_user LOGIN PASSWORD '123456';

CREATE DATABASE keycloak_db
  WITH OWNER keycloak_user
  TEMPLATE template0
  ENCODING 'UTF8';

CREATE DATABASE cadenzaflow_db
  WITH OWNER cadenzaflow_user
  TEMPLATE template0
  ENCODING 'UTF8';

CREATE DATABASE example_db
    WITH OWNER example_user
    TEMPLATE template0
    ENCODING 'UTF8';