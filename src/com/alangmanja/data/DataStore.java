package com.alangmanja.data;

import com.alangmanja.model.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TEMPORARY in-memory data layer (1st draft).
 *
 * It replaces the PHP file config/database.php (the JSON "fake database").
 * Every method here will later be re-written with JDBC + MySQL
 * (see database/schema.sql). The VIEW classes only call these methods,
 * so when the database is ready you only change THIS class (or split it into DAO classes).
 */
public final class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    public static DataStore get() {
        return INSTANCE;
    }

    private final List<User> users = new ArrayList<>();
    private final List<Accommodation> accommodations = new ArrayList<>();
    private final List<Activity> activities = new ArrayList<>();
    private final List<Promotion> promotions = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private final List<BbqBooking> bbqBookings = new ArrayList<>();
    private final List<LostFoundItem> lostFound = new ArrayList<>();
    private final List<Review> reviews = new ArrayList<>();

    private int bookingCounter = 0;

    private DataStore() {
        seed();
    }

    /** Sample data copied from the PHP project's /data/*.json files. */
    private void seed() {
        users.add(new User(1, "Resort Admin", "000000000000", "0123456789",
                "admin@alangmanja.com", hash("admin123"), "admin", LocalDateTime.now()));
        users.add(new User(2, "Demo Guest", "990101011234", "0198765432",
                "demo@alangmanja.com", hash("demo123"), "customer", LocalDateTime.now()));

        accommodations.add(new Accommodation(1, "chalet", "Riverside Chalet",
                "Comfortable chalet with beautiful river view, perfect for families.", 250.00, 6, true));
        accommodations.add(new Accommodation(2, "campsite", "Nature Campsite",
                "Spacious camping area surrounded by nature.", 50.00, 4, true));
        accommodations.add(new Accommodation(3, "gazebo", "Riverside Gazebo",
                "Relax and enjoy the beautiful scenery with family.", 80.00, 10, true));

        activities.add(new Activity(1, "BBQ Session", "Enjoy delicious BBQ with family and friends.", 30.00, false));
        activities.add(new Activity(2, "River Bathing", "Experience refreshing natural river water.", 0.00, true));
        activities.add(new Activity(3, "Campfire Night", "Cozy campfire with stories and marshmallows.", 50.00, false));
        activities.add(new Activity(4, "Kayaking", "Explore the river with our kayaks.", 40.00, false));
        activities.add(new Activity(5, "Hiking", "Guided nature walks through the jungle.", 35.00, false));
        activities.add(new Activity(6, "Outdoor Games", "Badminton, volleyball, and more.", 0.00, true));

        promotions.add(new Promotion(1, "Family Package", "20% discount for family bookings of 4 or more persons.",
                20, LocalDate.of(2026, 12, 31), true));
        promotions.add(new Promotion(2, "Weekend Deal", "Book 2 nights and get 1 BBQ set completely free!",
                15, LocalDate.of(2026, 11, 30), true));
        promotions.add(new Promotion(3, "Student Package", "Special rates for university groups of 10 or more.",
                25, LocalDate.of(2026, 12, 31), true));
    }

    // ------------------------------------------------------------------ helpers
    public static String hash(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private int nextId(List<?> list, java.util.function.ToIntFunction<Object> idOf) {
        int max = 0;
        for (Object o : list) {
            max = Math.max(max, idOf.applyAsInt(o));
        }
        return max + 1;
    }

    // ------------------------------------------------------------------ users
    public User login(String email, String password) {
        User u = findUserByEmail(email);
        return (u != null && u.getPasswordHash().equals(hash(password))) ? u : null;
    }

    /** Customer login: only accounts with role "customer". */
    public User loginCustomer(String email, String password) {
        User u = login(email, password);
        return (u != null && "customer".equals(u.getRole())) ? u : null;
    }

    /**
     * Admin login: username is the part before the @ of the admin e-mail
     * (admin@alangmanja.com -> "admin"). The full e-mail is accepted too.
     * Phase 2: change this to "SELECT ... WHERE username=? AND role='admin'".
     */
    public User loginAdmin(String username, String password) {
        for (User u : users) {
            if (!"admin".equals(u.getRole())) {
                continue;
            }
            String shortName = u.getEmail().split("@")[0];
            if ((shortName.equalsIgnoreCase(username) || u.getEmail().equalsIgnoreCase(username))
                    && u.getPasswordHash().equals(hash(password))) {
                return u;
            }
        }
        return null;
    }

    public User findUserByEmail(String email) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }

    public User findUserById(int id) {
        for (User u : users) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    public User createUser(String name, String ic, String phone, String email, String password) {
        User u = new User(nextId(users, o -> ((User) o).getId()), name, ic, phone, email,
                hash(password), "customer", LocalDateTime.now());
        users.add(u);
        return u;
    }

    /** @return false if the e-mail is already used by another account. */
    public boolean updateUser(int id, String name, String phone, String email) {
        User other = findUserByEmail(email);
        if (other != null && other.getId() != id) {
            return false;
        }
        User u = findUserById(id);
        u.setName(name);
        u.setPhone(phone);
        u.setEmail(email);
        return true;
    }

    public int countUsers() {
        return users.size();
    }

    // ------------------------------------------------------------------ accommodation
    public List<Accommodation> getAccommodations() {
        return new ArrayList<>(accommodations);
    }

    public Accommodation findAccommodation(int id) {
        for (Accommodation a : accommodations) {
            if (a.getId() == id) {
                return a;
            }
        }
        return null;
    }

    /** True when no active booking of this accommodation overlaps the requested dates. */
    public boolean isAvailable(int accommodationId, LocalDate in, LocalDate out) {
        for (Booking b : bookings) {
            if (b.getAccommodationId() != accommodationId) {
                continue;
            }
            if (b.getStatus().equals("rejected") || b.getStatus().equals("cancelled")) {
                continue;
            }
            if (in.isBefore(b.getCheckOut()) && out.isAfter(b.getCheckIn())) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------ bookings
    public Booking createBooking(int userId, int accId, LocalDate in, LocalDate out, int guests, double total) {
        bookingCounter++;
        String code = String.format("BK-%d-%03d", LocalDate.now().getYear(), bookingCounter);
        Booking b = new Booking(nextId(bookings, o -> ((Booking) o).getId()), code, userId, accId,
                in, out, guests, total, "pending", "unpaid", null, LocalDateTime.now());
        bookings.add(b);
        return b;
    }

    public List<Booking> getBookingsByUser(int userId) {
        List<Booking> r = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getUserId() == userId) {
                r.add(b);
            }
        }
        r.sort((x, y) -> y.getCreatedAt().compareTo(x.getCreatedAt()));
        return r;
    }

    public List<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    public Booking findBooking(int id) {
        for (Booking b : bookings) {
            if (b.getId() == id) {
                return b;
            }
        }
        return null;
    }

    public void submitPayment(int bookingId, String receiptPath) {
        Booking b = findBooking(bookingId);
        b.setPaymentStatus("pending_verification");
        b.setPaymentReceipt(receiptPath);
        b.setStatus("under_review");
    }

    /** Admin action. */
    public void approveBooking(int bookingId) {
        Booking b = findBooking(bookingId);
        b.setStatus("confirmed");
        b.setPaymentStatus("paid");
    }

    /** Admin action. */
    public void rejectBooking(int bookingId) {
        Booking b = findBooking(bookingId);
        b.setStatus("rejected");
        b.setPaymentStatus("unpaid");
    }

    public int countBookings(String status) {
        int n = 0;
        for (Booking b : bookings) {
            if (status == null || b.getStatus().equals(status)) {
                n++;
            }
        }
        return n;
    }

    public double totalRevenue() {
        double t = 0;
        for (Booking b : bookings) {
            if (b.getPaymentStatus().equals("paid")) {
                t += b.getTotalPrice();
            }
        }
        return t;
    }

    /** Bookings a guest may attach a BBQ to (status confirmed / under_review). */
    public List<Booking> getBbqEligibleBookings(int userId) {
        List<Booking> r = new ArrayList<>();
        for (Booking b : getBookingsByUser(userId)) {
            if (b.getStatus().equals("confirmed") || b.getStatus().equals("under_review")) {
                r.add(b);
            }
        }
        return r;
    }

    public void createBbqBooking(int bookingId, String pkg, LocalDate date,
            java.time.LocalTime time, int pax, double price) {
        bbqBookings.add(new BbqBooking(nextId(bbqBookings, o -> ((BbqBooking) o).getId()),
                bookingId, pkg, date, time, pax, price));
    }

    // ------------------------------------------------------------------ activities / promotions
    public List<Activity> getActivities() {
        return new ArrayList<>(activities);
    }

    public List<Promotion> getActivePromotions() {
        List<Promotion> r = new ArrayList<>();
        for (Promotion p : promotions) {
            if (p.isActive() && (p.getValidUntil() == null || !p.getValidUntil().isBefore(LocalDate.now()))) {
                r.add(p);
            }
        }
        return r;
    }

    // ------------------------------------------------------------------ lost & found
    public void createLostFound(int userId, String item, String desc, LocalDate date, String location) {
        lostFound.add(new LostFoundItem(nextId(lostFound, o -> ((LostFoundItem) o).getId()),
                userId, item, desc, date, location, "pending"));
    }

    public List<LostFoundItem> getLostFoundByUser(int userId) {
        List<LostFoundItem> r = new ArrayList<>();
        for (LostFoundItem i : lostFound) {
            if (i.getUserId() == userId) {
                r.add(i);
            }
        }
        return r;
    }

    // ------------------------------------------------------------------ reviews
    public Review findReviewByBooking(int bookingId) {
        for (Review r : reviews) {
            if (r.getBookingId() == bookingId) {
                return r;
            }
        }
        return null;
    }

    public void createReview(int userId, int bookingId, int rating, String comment) {
        reviews.add(new Review(nextId(reviews, o -> ((Review) o).getId()),
                userId, bookingId, rating, comment, LocalDateTime.now()));
    }
}
