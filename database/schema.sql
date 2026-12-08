-- Car Rental schema with sample cars, one demo staff account and the VIP setting.
-- No customer or booking data. Based on a phpMyAdmin SQL dump.
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `carrental_user`
--

CREATE DATABASE IF NOT EXISTS `carrental_user` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `carrental_user`;

-- --------------------------------------------------------

--
-- Table structure for table `bookings`
--

CREATE TABLE `bookings` (
  `id` int(11) NOT NULL,
  `booking_ref` varchar(20) DEFAULT NULL,
  `customer_id` int(11) DEFAULT NULL,
  `car_id` int(11) DEFAULT NULL,
  `pickup_date` datetime DEFAULT NULL,
  `return_date` datetime DEFAULT NULL,
  `total` decimal(10,2) DEFAULT NULL,
  `status` varchar(20) DEFAULT 'Pending',
  `note` text DEFAULT NULL,
  `handled_by` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `cars`
--

CREATE TABLE `cars` (
  `id` int(11) NOT NULL,
  `model` varchar(50) DEFAULT NULL,
  `plate` varchar(20) DEFAULT NULL,
  `daily_rate` decimal(10,2) DEFAULT NULL,
  `status` varchar(20) DEFAULT 'Available',
  `car_hpp` int(11) DEFAULT 0,
  `brand` varchar(50) DEFAULT '',
  `type` varchar(50) DEFAULT '',
  `year` int(11) DEFAULT 2024,
  `seats` int(11) DEFAULT 5,
  `transmission` varchar(20) DEFAULT 'Automatic',
  `fuel_type` varchar(20) DEFAULT 'Gasoline',
  `car_type` varchar(50) DEFAULT 'Sedan',
  `car_brand` varchar(50) DEFAULT 'Toyota'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `cars`
--

INSERT INTO `cars` (`id`, `model`, `plate`, `daily_rate`, `status`, `car_hpp`, `brand`, `type`, `year`, `seats`, `transmission`, `fuel_type`, `car_type`, `car_brand`) VALUES
(1, 'Toyota Wigo', 'ABC-1234', 2500.00, 'Available', 0, '', '', 2024, 5, 'Automatic', 'Gasoline', 'SUV', 'Toyota'),
(2, 'Mitsubishi Mirage', 'MIR-2020', 2500.00, 'Available', 0, '', '', 2024, 5, 'Automatic', 'Gasoline', 'SUV', 'Toyota'),
(3, 'Ford Everest', 'EVE-3030', 4500.00, 'Available', 0, '', '', 2024, 5, 'Automatic', 'Gasoline', 'SUV', 'Toyota'),
(4, 'Suzuki Wagon', 'WGN-4040', 1500.00, 'Available', 0, '', '', 2024, 5, 'Automatic', 'Gasoline', 'Van', 'Toyota'),
(5, 'Toyota Alphard', 'ALP-5050', 5500.00, 'Rented', 0, '', '', 2024, 5, 'Automatic', 'Gasoline', 'Van', 'Toyota'),
(6, 'Toyota Hiace', 'HAC-6060', 4500.00, 'Available', 0, '', '', 2024, 5, 'Automatic', 'Gasoline', 'Van', 'Toyota'),
(7, 'Hilux Travo', 'TRV-7070', 6500.00, 'Maintenance', 0, '', '', 2024, 5, 'Automatic', 'Gasoline', 'Pickup', 'Toyota'),
(8, 'Ford Ranger', 'RNG-8080', 3500.00, 'Available', 0, '', '', 2024, 5, 'Automatic', 'Gasoline', 'Pickup', 'Toyota'),
(9, 'Toyota Hilux', 'HLX-9090', 6500.00, 'Available', 0, '', '', 2024, 5, 'Automatic', 'Gasoline', 'Pickup', 'Toyota');

-- --------------------------------------------------------

--
-- Table structure for table `customers`
--

CREATE TABLE `customers` (
  `id` int(11) NOT NULL,
  `full_name` varchar(100) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `license_no` varchar(50) DEFAULT NULL,
  `completed_rentals` int(11) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `staff`
--

CREATE TABLE `staff` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `role` varchar(20) DEFAULT 'STAFF',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `salt` varchar(255) DEFAULT '',
  `password_hash` varchar(255) DEFAULT ''
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `staff`
--

INSERT INTO `staff` (`id`, `username`, `password`, `full_name`, `role`, `created_at`, `salt`, `password_hash`) VALUES
(1, 'staff1', '12345', 'Staff User', 'STAFF', '2026-10-25 11:56:47', '', '');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `name` varchar(50) NOT NULL,
  `surname` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `mobile` varchar(20) NOT NULL,
  `password` varchar(255) NOT NULL,
  `license_no` varchar(50) NOT NULL,
  `license_front` varchar(255) DEFAULT NULL,
  `license_back` varchar(255) DEFAULT NULL,
  `address` varchar(255) NOT NULL,
  `city` varchar(50) NOT NULL,
  `province_zip` varchar(50) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `role` enum('CUSTOMER','STAFF','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
  `profile_picture` mediumblob DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bookings`
--
ALTER TABLE `bookings`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_bookings_ref` (`booking_ref`),
  ADD KEY `idx_bookings_car_status_dates` (`car_id`,`status`,`pickup_date`,`return_date`);

--
-- Indexes for table `cars`
--
ALTER TABLE `cars`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `customers`
--
ALTER TABLE `customers`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `staff`
--
ALTER TABLE `staff`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bookings`
--
ALTER TABLE `bookings`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=1;

--
-- AUTO_INCREMENT for table `cars`
--
ALTER TABLE `cars`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `customers`
--
ALTER TABLE `customers`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=1;

--
-- AUTO_INCREMENT for table `staff`
--
ALTER TABLE `staff`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=1;

--
-- Shared settings (both apps read the VIP threshold from here)
--
CREATE TABLE `app_settings` (
  `setting_key` varchar(50) NOT NULL,
  `setting_value` varchar(100) NOT NULL,
  PRIMARY KEY (`setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `app_settings` (`setting_key`, `setting_value`) VALUES
('vip_threshold', '3');

--
-- Both apps must write the same status words
--
ALTER TABLE `bookings`
  ADD CONSTRAINT `chk_booking_status`
  CHECK (`status` IN ('Pending','Confirmed','Rejected','On Rent','Completed','Cancelled'));
ALTER TABLE `cars`
  ADD CONSTRAINT `chk_car_status`
  CHECK (`status` IN ('Available','Reserved','Rented','Maintenance'));

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
