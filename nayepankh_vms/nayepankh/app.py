"""
NayePankh Foundation - Volunteer Management System
Flask Backend Application
"""

from flask import Flask, render_template, request, redirect, url_for, session, jsonify, flash
import sqlite3
import hashlib
import os
from datetime import datetime
from functools import wraps

app = Flask(__name__)
app.secret_key = 'nayepankh_secret_key_2024'
DATABASE = 'nayepankh.db'

def get_db():
    conn = sqlite3.connect(DATABASE)
    conn.row_factory = sqlite3.Row
    return conn

def init_db():
    with get_db() as db:
        db.executescript('''
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                fullname TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                role TEXT DEFAULT 'user',
                created_at TEXT DEFAULT CURRENT_TIMESTAMP
            );
            CREATE TABLE IF NOT EXISTS volunteers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                fullname TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                phone TEXT NOT NULL,
                skills TEXT NOT NULL,
                availability TEXT NOT NULL,
                address TEXT,
                age INTEGER,
                experience TEXT,
                motivation TEXT,
                status TEXT DEFAULT 'active',
                registration_date TEXT DEFAULT CURRENT_TIMESTAMP
            );
        ''')
        admin_pw = hashlib.sha256('admin123'.encode()).hexdigest()
        db.execute('INSERT OR IGNORE INTO users (fullname,email,password,role) VALUES (?,?,?,?)',
                   ('Admin User','admin@nayepankh.org',admin_pw,'admin'))
        # Seed sample volunteers
        samples = [
            ('Priya Sharma','priya@example.com','9876543210','Teaching, Mentoring','Weekends','Delhi',22,'1 year','Want to give back'),
            ('Arjun Mehta','arjun@example.com','9123456780','Web Development, Design','Weekdays','Mumbai',25,'2 years','Passionate about education'),
            ('Sneha Patel','sneha@example.com','9988776655','Healthcare, First Aid','Flexible','Pune',28,'3 years','Help underprivileged children'),
            ('Rahul Gupta','rahul@example.com','9876012345','Finance, Accounting','Weekends','Bangalore',30,'5 years','Make a difference'),
            ('Ananya Singh','ananya@example.com','9001234567','Photography, Social Media','Weekdays','Hyderabad',24,'1 year','Spread awareness'),
        ]
        for s in samples:
            try:
                db.execute('INSERT OR IGNORE INTO volunteers (fullname,email,phone,skills,availability,address,age,experience,motivation) VALUES (?,?,?,?,?,?,?,?,?)', s)
            except:
                pass
        db.commit()

def hash_password(p): return hashlib.sha256(p.encode()).hexdigest()

def login_required(f):
    @wraps(f)
    def dec(*a,**k):
        if 'user_id' not in session: return redirect(url_for('login'))
        return f(*a,**k)
    return dec

def admin_required(f):
    @wraps(f)
    def dec(*a,**k):
        if 'user_id' not in session or session.get('role')!='admin': return redirect(url_for('login'))
        return f(*a,**k)
    return dec

@app.route('/') 
def index(): return render_template('index.html', user=session.get('fullname'))

@app.route('/about')
def about(): return render_template('about.html', user=session.get('fullname'))

@app.route('/opportunities')
def opportunities(): return render_template('opportunities.html', user=session.get('fullname'))

@app.route('/contact')
def contact(): return render_template('contact.html', user=session.get('fullname'))

@app.route('/register', methods=['GET','POST'])
def register():
    if request.method=='POST':
        fn=request.form.get('fullname','').strip()
        em=request.form.get('email','').strip()
        pw=request.form.get('password','')
        cp=request.form.get('confirm_password','')
        if not all([fn,em,pw,cp]): return jsonify({'success':False,'message':'All fields required.'})
        if pw!=cp: return jsonify({'success':False,'message':'Passwords do not match.'})
        if len(pw)<6: return jsonify({'success':False,'message':'Password must be 6+ characters.'})
        try:
            with get_db() as db:
                db.execute('INSERT INTO users (fullname,email,password) VALUES (?,?,?)',(fn,em,hash_password(pw)))
                db.commit()
            return jsonify({'success':True,'message':'Account created! Please log in.'})
        except sqlite3.IntegrityError:
            return jsonify({'success':False,'message':'Email already registered.'})
    return render_template('register.html')

@app.route('/login', methods=['GET','POST'])
def login():
    if request.method=='POST':
        em=request.form.get('email','').strip()
        pw=request.form.get('password','')
        with get_db() as db:
            u=db.execute('SELECT * FROM users WHERE email=? AND password=?',(em,hash_password(pw))).fetchone()
        if u:
            session['user_id']=u['id']; session['fullname']=u['fullname']
            session['email']=u['email']; session['role']=u['role']
            dest='admin' if u['role']=='admin' else 'dashboard'
            return jsonify({'success':True,'redirect':url_for(dest)})
        return jsonify({'success':False,'message':'Invalid email or password.'})
    return render_template('login.html')

@app.route('/logout')
def logout(): session.clear(); return redirect(url_for('index'))

@app.route('/volunteer-register', methods=['GET','POST'])
def volunteer_register():
    if request.method=='POST':
        d={'fullname':request.form.get('fullname','').strip(),
           'email':request.form.get('email','').strip(),
           'phone':request.form.get('phone','').strip(),
           'skills':','.join(request.form.getlist('skills')),
           'availability':request.form.get('availability',''),
           'address':request.form.get('address','').strip(),
           'age':request.form.get('age',None),
           'experience':request.form.get('experience','').strip(),
           'motivation':request.form.get('motivation','').strip()}
        if not all([d['fullname'],d['email'],d['phone'],d['skills'],d['availability']]):
            return jsonify({'success':False,'message':'Please fill all required fields.'})
        try:
            with get_db() as db:
                db.execute('INSERT INTO volunteers (fullname,email,phone,skills,availability,address,age,experience,motivation) VALUES (:fullname,:email,:phone,:skills,:availability,:address,:age,:experience,:motivation)',d)
                db.commit()
            return jsonify({'success':True,'message':'Registration successful! We will contact you soon.'})
        except sqlite3.IntegrityError:
            return jsonify({'success':False,'message':'Email already registered as volunteer.'})
    return render_template('volunteer_register.html', user=session.get('fullname'))

@app.route('/dashboard')
@login_required
def dashboard():
    with get_db() as db:
        vol=db.execute('SELECT * FROM volunteers WHERE email=?',(session['email'],)).fetchone()
    return render_template('dashboard.html',user=session.get('fullname'),email=session.get('email'),volunteer=vol)

@app.route('/admin')
@admin_required
def admin(): return render_template('admin.html',user=session.get('fullname'))

@app.route('/api/admin/stats')
@admin_required
def admin_stats():
    with get_db() as db:
        total=db.execute('SELECT COUNT(*) as c FROM volunteers').fetchone()['c']
        active=db.execute("SELECT COUNT(*) as c FROM volunteers WHERE status='active'").fetchone()['c']
        users=db.execute('SELECT COUNT(*) as c FROM users').fetchone()['c']
        recent=db.execute("SELECT COUNT(*) as c FROM volunteers WHERE registration_date>=date('now','-30 days')").fetchone()['c']
        avail=db.execute('SELECT availability,COUNT(*) as count FROM volunteers GROUP BY availability ORDER BY count DESC').fetchall()
        raw=db.execute('SELECT skills FROM volunteers').fetchall()
        sc={}
        for r in raw:
            for s in r['skills'].split(','):
                s=s.strip()
                if s: sc[s]=sc.get(s,0)+1
        top=[{'skill':s,'count':c} for s,c in sorted(sc.items(),key=lambda x:x[1],reverse=True)[:6]]
        monthly=db.execute("SELECT strftime('%Y-%m',registration_date) as month,COUNT(*) as count FROM volunteers GROUP BY month ORDER BY month DESC LIMIT 6").fetchall()
    return jsonify({'total':total,'active':active,'users':users,'recent':recent,
                    'availability':[{'label':r['availability'],'count':r['count']} for r in avail],
                    'top_skills':top,
                    'monthly':[{'month':r['month'],'count':r['count']} for r in reversed(monthly)]})

@app.route('/api/admin/volunteers')
@admin_required
def api_volunteers():
    search=request.args.get('search','').strip()
    skill=request.args.get('skill','').strip()
    avail=request.args.get('availability','').strip()
    page=int(request.args.get('page',1)); per=10
    q='SELECT * FROM volunteers WHERE 1=1'; params=[]
    if search: q+=' AND (fullname LIKE ? OR email LIKE ? OR phone LIKE ?)'; params+=[f'%{search}%']*3
    if skill: q+=' AND skills LIKE ?'; params+=[f'%{skill}%']
    if avail: q+=' AND availability=?'; params+=[avail]
    with get_db() as db:
        total=db.execute(q.replace('SELECT *','SELECT COUNT(*) as c'),params).fetchone()['c']
        rows=db.execute(q+f' ORDER BY registration_date DESC LIMIT {per} OFFSET {(page-1)*per}',params).fetchall()
    return jsonify({'volunteers':[dict(r) for r in rows],'total':total,'page':page,'pages':(total+per-1)//per})

@app.route('/api/admin/volunteers/<int:vid>', methods=['DELETE'])
@admin_required
def delete_volunteer(vid):
    with get_db() as db: db.execute('DELETE FROM volunteers WHERE id=?',(vid,)); db.commit()
    return jsonify({'success':True,'message':'Volunteer deleted.'})

@app.route('/api/admin/volunteers/<int:vid>/status', methods=['PATCH'])
@admin_required
def update_status(vid):
    status=request.json.get('status','active')
    with get_db() as db: db.execute('UPDATE volunteers SET status=? WHERE id=?',(status,vid)); db.commit()
    return jsonify({'success':True})

@app.route('/api/admin/export')
@admin_required
def export_csv():
    import csv,io
    with get_db() as db: rows=db.execute('SELECT * FROM volunteers ORDER BY registration_date DESC').fetchall()
    out=io.StringIO()
    w=csv.writer(out)
    w.writerow(['ID','Full Name','Email','Phone','Skills','Availability','Address','Age','Experience','Motivation','Status','Registration Date'])
    for r in rows: w.writerow([r['id'],r['fullname'],r['email'],r['phone'],r['skills'],r['availability'],r['address'],r['age'],r['experience'],r['motivation'],r['status'],r['registration_date']])
    from flask import Response
    return Response(out.getvalue(),mimetype='text/csv',headers={'Content-Disposition':'attachment; filename=volunteers.csv'})

@app.route('/api/contact', methods=['POST'])
def contact_form():
    name=request.form.get('name','').strip(); email=request.form.get('email','').strip()
    subject=request.form.get('subject','').strip(); message=request.form.get('message','').strip()
    if not all([name,email,message]): return jsonify({'success':False,'message':'Please fill all required fields.'})
    with open('contact_log.txt','a') as f:
        f.write(f"[{datetime.now()}] {name} <{email}> | {subject}\n{message}\n---\n")
    return jsonify({'success':True,'message':'Message sent! We will get back to you soon.'})

if __name__=='__main__':
    init_db()
    print("✅ NayePankh VMS running at http://127.0.0.1:5000")
    app.run(debug=True,host='0.0.0.0',port=5000)
