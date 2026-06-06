CREATE TABLE users (
                       username VARCHAR(50)  NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       CONSTRAINT pk_users PRIMARY KEY (username)
);

CREATE TABLE parking_lots (
                              lot_id      VARCHAR(50)    NOT NULL,
                              location    VARCHAR(255)   NOT NULL,
                              capacity    INT            NOT NULL DEFAULT 0,
                              occupied_spaces INT        NOT NULL DEFAULT 0,
                              cost_per_minute DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                              version     BIGINT         NOT NULL DEFAULT 0,
                              CONSTRAINT pk_parking_lots PRIMARY KEY (lot_id),
                              CONSTRAINT chk_capacity CHECK (capacity >= 0),
                              CONSTRAINT chk_occupied_spaces CHECK (occupied_spaces >= 0),
                              CONSTRAINT chk_occupied_not_exceed_capacity CHECK (occupied_spaces <= capacity),
                              CONSTRAINT chk_cost_per_minute CHECK (cost_per_minute >= 0)
);

CREATE TABLE vehicles (
                          license_plate VARCHAR(50)  NOT NULL,
                          vehicle_type  VARCHAR(20)  NOT NULL,
                          owner         VARCHAR(255) NOT NULL,
                          parking_lot_id VARCHAR(50),
                          version       BIGINT       NOT NULL DEFAULT 0,
                          CONSTRAINT pk_vehicles PRIMARY KEY (license_plate),
                          CONSTRAINT fk_vehicles_parking_lot FOREIGN KEY (parking_lot_id) REFERENCES parking_lots(lot_id),
                          CONSTRAINT chk_vehicle_type CHECK (vehicle_type IN ('CAR', 'MOTORCYCLE', 'TRUCK'))
);

CREATE TABLE parking_logs (
                              id            BIGINT         NOT NULL AUTO_INCREMENT,
                              lot_id        VARCHAR(50)    NOT NULL,
                              license_plate VARCHAR(50)    NOT NULL,
                              check_in_time TIMESTAMP      NOT NULL,
                              check_out_time TIMESTAMP,
                              CONSTRAINT pk_parking_logs PRIMARY KEY (id),
                              CONSTRAINT fk_logs_parking_lot FOREIGN KEY (lot_id) REFERENCES parking_lots(lot_id),
                              CONSTRAINT fk_logs_vehicle FOREIGN KEY (license_plate) REFERENCES vehicles(license_plate)
);
