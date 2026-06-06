INSERT INTO users (username, password) VALUES
                                           ('admin',     '$2a$10$wl08NYn2cPSoNTuRoESc2ecczyxSY7aS7TCJ.Dqu7C0asUqUsseBC'),
                                           ('jdelacruz', '$2a$10$wl08NYn2cPSoNTuRoESc2ecczyxSY7aS7TCJ.Dqu7C0asUqUsseBC'),
                                           ('msantos',   '$2a$10$wl08NYn2cPSoNTuRoESc2ecczyxSY7aS7TCJ.Dqu7C0asUqUsseBC');

-- Parking Lots
INSERT INTO parking_lots (lot_id, location, capacity, occupied_spaces, cost_per_minute, version) VALUES
                                                                                                     ('LOT-001', 'Makati CBD, Metro Manila', 50, 2, 5.00, 0),
                                                                                                     ('LOT-002', 'BGC, Taguig', 100, 1, 7.50, 0),
                                                                                                     ('LOT-003', 'Ortigas Center, Pasig', 75, 0, 4.00, 0),
                                                                                                     ('LOT-004', 'Quezon Avenue, QC', 30, 0, 3.50, 0);

-- Vehicles (2 currently parked, rest not)
INSERT INTO vehicles (license_plate, vehicle_type, owner, parking_lot_id, version) VALUES
                                                                                       ('ABC-1234', 'CAR',        'Juan dela Cruz',    'LOT-001', 0),
                                                                                       ('XYZ-5678', 'MOTORCYCLE', 'Maria Santos',      'LOT-001', 0),
                                                                                       ('DEF-9012', 'TRUCK',      'Pedro Reyes',       'LOT-002', 0),
                                                                                       ('GHI-3456', 'CAR',        'Ana Gonzales',      NULL,      0),
                                                                                       ('JKL-7890', 'CAR',        'Jose Rizal',        NULL,      0),
                                                                                       ('MNO-2345', 'MOTORCYCLE', 'Andres Bonifacio',  NULL,      0);

-- Parking Logs (closed logs = history, open logs = currently parked)
INSERT INTO parking_logs (lot_id, license_plate, check_in_time, check_out_time) VALUES
-- closed logs (history)
('LOT-001', 'GHI-3456', TIMESTAMPADD(HOUR, -5, CURRENT_TIMESTAMP), TIMESTAMPADD(HOUR, -3, CURRENT_TIMESTAMP)),
('LOT-002', 'JKL-7890', TIMESTAMPADD(HOUR, -8, CURRENT_TIMESTAMP), TIMESTAMPADD(HOUR, -6, CURRENT_TIMESTAMP)),
('LOT-003', 'MNO-2345', TIMESTAMPADD(HOUR, -2, CURRENT_TIMESTAMP), TIMESTAMPADD(MINUTE, -30, CURRENT_TIMESTAMP)),
-- open logs (currently parked)
('LOT-001', 'ABC-1234', TIMESTAMPADD(MINUTE, -10, CURRENT_TIMESTAMP), NULL),
('LOT-001', 'XYZ-5678', TIMESTAMPADD(MINUTE, -20, CURRENT_TIMESTAMP), NULL),
('LOT-002', 'DEF-9012', TIMESTAMPADD(MINUTE, -5, CURRENT_TIMESTAMP),  NULL);
