# Alang Manja Resort

Web version of the Alang Manja Resort booking system (Java, JSP, Servlets, Java DB / Derby).
It replaces the earlier Swing desktop version. The old version is still in the commit history.

## Features
- Customer register and login
- Browse accommodation and make bookings
- Upload payment receipt
- Admin approve or reject bookings
- BBQ booking, lost and found, reviews, promotions

## How to run (NetBeans)
1. Open the project in NetBeans (File > Open Project).
2. Go to the Services tab > Databases > Java DB > Create Database.
   Name: alangmanja, User: app, Password: app
3. Connect to the database, choose Execute Command, and run the contents of `database.sql`.
4. Start the Java DB server and run the project.

## Sample logins (from database.sql)
- Admin: username `admin`, password `admin123`
- Customer: `customer@example.com`, password `customer123`

## Interface
The interface follows the original PHP design (gold and green theme, hero photo, sidebar dashboard). Styles are in `web/css/style.css`, the shared header and footer are in `web/_head.jspf` and `web/_foot.jspf`. Icons and fonts load from the internet (Font Awesome and Google Fonts).

## Notes
- Database settings are in `src/java/com/alangmanja/util/Db.java`.
- Uploaded payment receipts are saved in a folder called `AlangManjaReceipts` in the user's home folder.

## Staff side
Log in with the staff account (username `admin`, password `admin123`). The staff dashboard has one card for each staff use case:
Manage reservations, Verify payment, Manage accommodations availability, Manage promotions, Manage lost and found reports and Generate reports.

If your database was created before the staff update, no extra SQL is needed: the app adds the new `available` column to the
`accommodations` table by itself the first time it runs. (Optional: `UPDATE users SET name='Staff' WHERE role='admin';` changes the name shown in the sidebar.)
