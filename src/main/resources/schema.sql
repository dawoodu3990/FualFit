create table if not exists users (
  id serial primary key, email varchar(254) unique not null, password_hash varchar(100) not null,
  age int not null, weight_lb int not null, height_in int not null,
  sex varchar(6) not null, activity numeric(4,3) not null);
create table if not exists foods (
  id serial primary key, user_id int not null references users(id) on delete cascade,
  name varchar(100) not null, calories int not null, eaten_on date not null);
