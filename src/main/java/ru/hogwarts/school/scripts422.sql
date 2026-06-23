CREATE TABLE car (
    id BIGSERIAL PRIMARY KEY,
    brand VARCHAR(255) NOT NULL,
    model VARCHAR(255) NOT NULL,
    price INT CHECK (price >= 0)
    );


    CREATE TABLE person (
        id BIGSERIAL PRIMARY KEY,
        name VARCHAR(255) NOT NULL,
        age INT CHECK (age >= 0),
        has_drivers_license BOOLEAN DEFAULT FALSE,
        car_id BIGINT,

        CONSTRAINT fk_person_car FOREIGN KEY (car_id) REFERENCES car(id)
    );