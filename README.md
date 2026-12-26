# Alang Manja Resort

Web version of the Alang Manja Resort booking system (Java, JSP, Servlets, Java DB / Derby).
It replaces the earlier Swing desktop version. The old version is still in the commit history.

## Features
- Customer and staff register and login
- Browse accommodation and make bookings
- Upload payment receipt
- Staff approve or reject bookings
- BBQ booking, lost and found, reviews, promotions

## How to run (NetBeans)
1. Open the project in NetBeans (File > Open Project).
2. Go to the Services tab > Databases > Java DB > Create Database.
   Name: alangmanja, User: app, Password: app
3. Connect to the database, choose Execute Command, and run `database.sql` (new database)
   or `database_update.sql` (you already have a database and want to keep your data).
4. Start the Java DB server and run the project.

## Accounts
There are no built-in accounts. Register on `registerForm.jsp`:
- Customer: Name, IC Number, Email, Phone Number, Password. Logs in with Email + Password.
- Staff: Name, Username, Email, Password. Logs in with Username + Password.
Passwords are saved as SHA-256 hashes.

## Interface
The interface follows the original PHP design (gold and green theme, hero photo, sidebar dashboard). Styles are in `web/css/style.css`, the shared header and footer are in `web/_head.jspf` and `web/_foot.jspf`. Icons and fonts load from the internet (Font Awesome and Google Fonts).

## Notes
- Database settings are in `src/java/com/alangmanja/util/Db.java`.
- Uploaded payment receipts are saved in a folder called `AlangManjaReceipts` in the user's home folder.

## Staff side
The first staff account is created on `registerForm.jsp`; after that, only a logged-in staff member can add new staff (Add Staff in the sidebar). Staff log in with their email and password and land on the staff dashboard (`/staff`), which has one card for each staff use case:
Manage reservations, Verify payment, Manage accommodations availability, Manage promotions, Manage lost and found reports and Generate reports.

## Reservations, BBQ and dates
- **Dates** are shown as `dd/mm/yyyy` everywhere. The date boxes use a date picker that is bundled in `web/vendor/flatpickr` (no internet needed); you can also type the date.
- **Double booking:** an accommodation cannot be booked on dates another customer already holds (those dates are crossed out in the picker). Only one BBQ can be booked per date.
- **Guests** default to 1 and cannot be more than the capacity of the accommodation. Staff change the capacity on the Accommodations page, and customers and the staff edit form follow it.
- **BBQ price** is added to the total of the reservation. If the reservation was already paid, the BBQ amount becomes a balance the customer pays from My Bookings; staff then verify only that amount.
- **Upgrading an older database:** no extra SQL is needed. The app adds the two new columns (`accommodations.available` and `bookings.paid_amount`) by itself the first time it connects.
