# 🕊️ NayePankh Foundation — Volunteer Management System

**A full-stack volunteer management platform for NayePankh Foundation** — built as an internship project covering Frontend, Web, Python, and Java development.

---

## 🚀 Tech Stack

| Layer      | Technology                          |
|------------|-------------------------------------|
| Frontend   | HTML5, CSS3, Vanilla JavaScript     |
| Backend    | Python 3 + Flask                    |
| Database   | SQLite (via Python `sqlite3`)        |
| Desktop    | Java Swing (separate app)           |

---

## 📁 Project Structure

```
nayepankh/
├── app.py                    # Flask application (all routes + logic)
├── nayepankh.db              # SQLite database (auto-created on first run)
├── requirements.txt          # Python dependencies
├── .gitignore
├── README.md
│
├── static/
│   ├── css/
│   │   └── main.css          # Full design system — dark mode, responsive
│   └── js/
│       └── main.js           # Dark mode, animations, nav, helpers
│
├── templates/                # Jinja2 HTML templates
│   ├── base.html             # Shared navbar, footer, theme toggle
│   ├── index.html            # Home page with hero + animated counters
│   ├── about.html            # Mission, values, team
│   ├── opportunities.html    # Volunteer opportunity cards
│   ├── contact.html          # Contact form
│   ├── login.html            # User login
│   ├── register.html         # User registration
│   ├── volunteer_register.html  # Multi-field volunteer form
│   ├── dashboard.html        # User dashboard
│   └── admin.html            # Admin panel with charts + table
│
└── java_app/
    ├── VolunteerManagementSystem.java   # Full Java Swing desktop app
    └── compile_and_run.sh              # Build + launch script
```

---

## ⚙️ Installation & Setup

### Prerequisites
- Python 3.8+
- pip
- Java JDK 11+ (for the desktop app)

### 1. Clone the Repository
```bash
git clone https://github.com/YOUR_USERNAME/nayepankh-vms.git
cd nayepankh-vms
```

### 2. Create a Virtual Environment
```bash
python -m venv venv
# Windows:
venv\Scripts\activate
# macOS/Linux:
source venv/bin/activate
```

### 3. Install Dependencies
```bash
pip install -r requirements.txt
```

### 4. Run the Flask App
```bash
python app.py
```
Open your browser at: **http://127.0.0.1:5000**

The database and default admin account are created automatically.

### 5. Default Admin Credentials
| Field    | Value                  |
|----------|------------------------|
| Email    | admin@nayepankh.org    |
| Password | admin123               |

---

## 🖥️ Java Desktop App

### Compile & Run
```bash
cd java_app
javac VolunteerManagementSystem.java
java VolunteerManagementSystem
```
Or use the shell script:
```bash
bash compile_and_run.sh
```

### Java App Features
- ➕ Add volunteers with a form
- 👥 View all volunteers in a table
- 🔍 Search by name, email, phone, skill
- 🗑️ Delete with confirmation
- 📤 Export to CSV
- 🌙 Dark / Light theme toggle
- 💾 Persistent file storage (`volunteers.dat`)
- 📊 Dashboard with live statistics

---

## 🌐 Web App Features

### Public Pages
- **Home** — Hero, stats, programs, call-to-action
- **About** — Mission, values, leadership team
- **Opportunities** — Browse 6 volunteer roles
- **Contact** — Message form with backend logging

### Auth
- User registration + login with hashed passwords
- Session-based authentication
- Role-based access (user / admin)

### Volunteer Registration
- Multi-field form (name, email, phone, skills checkboxes, availability, motivation)
- Duplicate email detection
- AJAX submission with feedback

### User Dashboard
- View your volunteer profile
- See upcoming opportunities
- Quick stats

### Admin Panel (`/admin`)
- 📊 Overview with 4 stat cards
- 📈 3 Chart.js charts (monthly trend, availability, skills)
- 👥 Paginated volunteer table with search + filter
- 🗑️ Delete volunteers (with modal confirmation)
- 📤 Export all data as CSV
- 📋 In-browser text summary report

---

## 🎨 Design System

- **Primary colour:** Deep Teal `#1e8a91`
- **Accent:** Warm Amber `#f59e0b`
- **Background:** Soft Cream `#faf8f5`
- **Typography:** Playfair Display (headings) + Inter (body)
- **Dark mode:** Full dark theme, persisted in `localStorage`
- **Animations:** Scroll-triggered fade-up via IntersectionObserver
- **Responsive:** Mobile-first, breakpoints at 600px and 900px

---

## 🚢 Deploying to GitHub

```bash
git init
git add .
git commit -m "feat: complete NayePankh Volunteer Management System"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/nayepankh-vms.git
git push -u origin main
```

### Deploy Web App (free options)
| Platform  | Command / Steps |
|-----------|-----------------|
| **Render** | Connect GitHub repo → New Web Service → Python → `python app.py` |
| **Railway**| `railway init && railway up` |
| **Heroku** | Add `Procfile`: `web: python app.py` → `git push heroku main` |

---

## 📋 Database Schema

```sql
-- Users (authentication)
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    fullname TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,          -- SHA-256 hashed
    role TEXT DEFAULT 'user',        -- 'user' or 'admin'
    created_at TEXT DEFAULT CURRENT_TIMESTAMP
);

-- Volunteers (program registrations)
CREATE TABLE volunteers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    fullname TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    phone TEXT NOT NULL,
    skills TEXT NOT NULL,            -- comma-separated
    availability TEXT NOT NULL,
    address TEXT,
    age INTEGER,
    experience TEXT,
    motivation TEXT,
    status TEXT DEFAULT 'active',
    registration_date TEXT DEFAULT CURRENT_TIMESTAMP
);
```

---

## 🧑‍💻 Internship Coverage

| Domain               | What's Implemented |
|----------------------|--------------------|
| **Frontend**         | Responsive UI, dark mode, animations, card components, hero section |
| **Web Development**  | Multi-page site, interactive AJAX forms, dynamic navigation |
| **Python**           | Flask backend, SQLite CRUD, session auth, CSV export, admin API |
| **Java**             | Swing desktop app with persistence, search, export, dark theme |

---

## 👥 Contributors

Built for **NayePankh Foundation** as an internship project.

---

*"Giving wings to every dream."* 🕊️
