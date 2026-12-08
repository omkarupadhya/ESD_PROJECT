"""Builds docs/Database_Design.pdf (Deliverable #2) from the class diagram and the SQL scripts."""
import sys
from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.platypus import (Image, KeepTogether, PageBreak, Paragraph, Preformatted,
                                SimpleDocTemplate, Spacer, Table, TableStyle)

ROOT = Path(sys.argv[1]).resolve()          # academic-erp/
OUT = ROOT / "docs" / "Database_Design.pdf"
DIAGRAM = ROOT / "docs" / "src" / "class_diagram.png"
SQL_DIR = ROOT / "database"

BLUE = colors.HexColor("#2f5bd3")
GREY = colors.HexColor("#6b7489")
LIGHT = colors.HexColor("#eef2fb")

ss = getSampleStyleSheet()
H1 = ParagraphStyle("H1", parent=ss["Heading1"], fontSize=16, textColor=BLUE, spaceBefore=6, spaceAfter=8)
H2 = ParagraphStyle("H2", parent=ss["Heading2"], fontSize=12.5, textColor=colors.HexColor("#1c2333"), spaceBefore=10, spaceAfter=6)
BODY = ParagraphStyle("Body", parent=ss["BodyText"], fontSize=11, leading=15, spaceAfter=6)
CELL = ParagraphStyle("Cell", parent=BODY, fontSize=9.5, leading=12, spaceAfter=0)
CELLB = ParagraphStyle("CellB", parent=CELL, fontName="Helvetica-Bold", textColor=colors.white)
CODE = ParagraphStyle("Code", fontName="Courier", fontSize=8.3, leading=10.4, backColor=colors.HexColor("#f6f7fa"),
                      borderColor=colors.HexColor("#dde1ea"), borderWidth=0.5, borderPadding=6, spaceBefore=4, spaceAfter=10)
TITLE = ParagraphStyle("Title", parent=ss["Title"], fontSize=24, textColor=BLUE, alignment=TA_CENTER, spaceAfter=10)
SUB = ParagraphStyle("Sub", parent=BODY, alignment=TA_CENTER, fontSize=13, leading=18, textColor=GREY)


def p(text, style=BODY):
    return Paragraph(text, style)


def table(rows, widths, header=True):
    data = [[p(c, CELLB if (header and i == 0) else CELL) for c in r] for i, r in enumerate(rows)]
    t = Table(data, colWidths=widths, repeatRows=1 if header else 0)
    style = [
        ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#cfd5e2")),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("TOPPADDING", (0, 0), (-1, -1), 4), ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, LIGHT]),
    ]
    if header:
        style.append(("BACKGROUND", (0, 0), (-1, 0), BLUE))
    t.setStyle(TableStyle(style))
    return t


def footer(canvas, doc):
    canvas.saveState()
    canvas.setFont("Helvetica", 8.5)
    canvas.setFillColor(GREY)
    canvas.drawString(2 * cm, 1.2 * cm, "Academic ERP – Use Case 1.1 Student Admission – Database Design")
    canvas.drawRightString(A4[0] - 2 * cm, 1.2 * cm, f"Page {doc.page}")
    canvas.restoreState()


story = []

# ------------------------------------------------------------------ title
story += [Spacer(1, 4 * cm), p("Academic ERP", TITLE),
          p("Use Case 1.1 – Student Admission", SUB),
          p("Deliverable #2 – Database Design", SUB), Spacer(1, 1.2 * cm),
          p("Conceptual design (class diagram) · Logical design (OR mapping) · Implementation design (SQL scripts)", SUB),
          Spacer(1, 3 * cm),
          table([["Name", "&nbsp;"], ["Roll number", "&nbsp;"], ["Course", "Enterprise Software Development"],
                 ["GitHub repository", "&nbsp;"]], [5 * cm, 9 * cm], header=False),
          PageBreak()]

# ------------------------------------------------------------------ 1 intro
story += [p("1. Scope", H1),
          p("<b>Use case 1.1 – Student Admission:</b> the system asks for the student's details including a photograph "
            "(stored as a file, <b>not as a BLOB / bytea</b>) and the domain (drop-down selection such as iMTech CSE, MTech ECE). "
            "Based on the selected domain a unique roll number is assigned following the pattern "
            "<font face='Courier'>IMT20xxxxx</font>, <font face='Courier'>MT20xxxxx</font>, <font face='Courier'>MS20xxxxx</font>."),
          p("The design follows the Academic-ERP reference UML. Only the classes needed for this use case are included:"),
          table([
              ["Class / table", "Why it is needed"],
              ["Student (students)", "The entity being created by the admission."],
              ["Domain (domains)", "Drop-down values; capacity check; program and batch decide the roll number."],
              ["Specialisation (specialisation)", "students.specialisation is a foreign key in the reference UML. It is NULL at admission "
                                                  "and filled later by use case 5.2."],
              ["Placement, Organisation (placement, organisations)", "students.placement_id is a foreign key in the reference UML. "
                                                                     "NULL at admission; filled later by use case 8.6."],
              ["Employee, Department (employees, departments)", "Role-based access control: an employee of the <i>Admin</i> department "
                                                                "logs in with Google and receives the ADMIN role."],
          ], [5.5 * cm, 11.5 * cm]),
          Spacer(1, 8)]

# ------------------------------------------------------------------ 2 conceptual
story += [PageBreak(), p("2. Conceptual Design – Class Diagram", H1),
          p("Blue: classes at the centre of the admission. Grey: classes referenced by the student but populated by later "
            "use cases. Green: classes used for login roles (RBAC)."),
          Image(str(DIAGRAM), width=16.5 * cm, height=16.5 * cm * 1330 / 1560, kind="proportional"),
          p("Associations", H2),
          table([
              ["Association", "Multiplicity", "Meaning"],
              ["Student – Domain", "0..* to 1", "Every student belongs to exactly one domain; a domain has many students (up to its capacity)."],
              ["Student – Specialisation", "0..* to 0..1", "A student may earn one specialisation (computed later)."],
              ["Student – Placement", "0..* to 0..1", "A student may be placed through one placement offer (set later)."],
              ["Placement – Organisation", "0..* to 1", "Every placement offer belongs to one organisation."],
              ["Employee – Department", "0..* to 0..1", "An employee works in one department."],
          ], [4.2 * cm, 2.8 * cm, 10 * cm])]

# ------------------------------------------------------------------ 3 logical
story += [PageBreak(), p("3. Logical Design – OR Mapping", H1),
          p("Mapping rules applied", H2),
          table([
              ["Rule", "Applied as"],
              ["Each class becomes a table", "Student → <font face='Courier'>students</font>, Domain → <font face='Courier'>domains</font>, ... (names as in the reference UML)."],
              ["Each attribute becomes a column", "camelCase attribute → snake_case column, e.g. rollNumber → roll_number."],
              ["Object identity becomes a surrogate primary key", "INT GENERATED BY DEFAULT AS IDENTITY (student_id, domain_id, ...); JPA: @GeneratedValue(strategy = IDENTITY)."],
              ["Many-to-one association becomes a foreign key on the 'many' side",
               "students.domain → domains.domain_id; students.specialisation → specialisation.specialisation_id; "
               "students.placement_id → placement.id; placement.organisation → organisations.id; employees.department → departments.department_id."],
              ["Multiplicity 1 becomes NOT NULL FK, 0..1 becomes nullable FK", "students.domain is NOT NULL; students.specialisation and students.placement_id are nullable."],
              ["{unique} becomes a UNIQUE constraint", "roll_number, students.email, employees.email, specialisation.code, departments.name, (program, batch)."],
              ["Photograph is a file reference", "photograph_path VARCHAR(255) stores a relative path such as "
                                                 "<font face='Courier'>students/imt2024001-&lt;uuid&gt;.jpg</font>; the image is on disk."],
          ], [5.5 * cm, 11.5 * cm]),
          p("Relational schema", H2),
          p("<font face='Courier' size='9.5'>"
            "departments(<u>department_id</u>, name, capacity)<br/>"
            "employees(<u>employee_id</u>, first_name, last_name, email, title, photograph_path, <i>department</i>→departments)<br/>"
            "domains(<u>domain_id</u>, program, batch, capacity, qualification)<br/>"
            "specialisation(<u>specialisation_id</u>, code, name, description, year, credits_required)<br/>"
            "organisations(<u>id</u>, name, address)<br/>"
            "placement(<u>id</u>, <i>organisation</i>→organisations, profile, description, intake, minimum_grade)<br/>"
            "students(<u>student_id</u>, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits,<br/>"
            "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;graduation_year, <i>domain</i>→domains, <i>specialisation</i>→specialisation, <i>placement_id</i>→placement)"
            "</font>"),
          p("<u>underline</u> = primary key, <i>italic</i> = foreign key."),
          ]

students_cols = [
    ["Column", "Type", "Constraints", "Java attribute (Student.java)"],
    ["student_id", "INT", "PK, IDENTITY", "Integer studentId (@Id @GeneratedValue IDENTITY)"],
    ["roll_number", "VARCHAR(20)", "NOT NULL, UNIQUE", "String rollNumber"],
    ["first_name", "VARCHAR(50)", "NOT NULL", "String firstName"],
    ["last_name", "VARCHAR(50)", "", "String lastName"],
    ["email", "VARCHAR(100)", "NOT NULL, UNIQUE", "String email"],
    ["photograph_path", "VARCHAR(255)", "NOT NULL", "String photographPath (path only)"],
    ["cgpa", "NUMERIC(4,2)", "CHECK 0–10, NULL", "BigDecimal cgpa"],
    ["total_credits", "INT", "NOT NULL DEFAULT 0, CHECK ≥ 0", "Integer totalCredits"],
    ["graduation_year", "INT", "", "Integer graduationYear"],
    ["domain", "INT", "NOT NULL, FK → domains", "@ManyToOne Domain domain"],
    ["specialisation", "INT", "FK → specialisation, NULL", "@ManyToOne Specialisation specialisation"],
    ["placement_id", "INT", "FK → placement, NULL", "Integer placementId"],
]
domains_cols = [
    ["Column", "Type", "Constraints", "Java attribute (Domain.java)"],
    ["domain_id", "INT", "PK, IDENTITY", "Integer domainId"],
    ["program", "VARCHAR(50)", "NOT NULL, UNIQUE(program, batch)", "String program"],
    ["batch", "INT", "NOT NULL, CHECK 2000–2099", "Integer batch"],
    ["capacity", "INT", "NOT NULL, CHECK > 0", "Integer capacity"],
    ["qualification", "VARCHAR(255)", "", "String qualification"],
]
emp_cols = [
    ["Table.column", "Type", "Constraints", "Java attribute"],
    ["departments.department_id", "INT", "PK", "Department.departmentId"],
    ["departments.name", "VARCHAR(50)", "NOT NULL, UNIQUE", "Department.name"],
    ["departments.capacity", "INT", "NOT NULL, CHECK > 0", "Department.capacity"],
    ["employees.employee_id", "INT", "PK", "Employee.employeeId"],
    ["employees.email", "VARCHAR(100)", "NOT NULL, UNIQUE", "Employee.email (login e-mail)"],
    ["employees.department", "INT", "FK → departments", "@ManyToOne Department department"],
]
W = [3.4 * cm, 2.9 * cm, 4.5 * cm, 6.2 * cm]
story += [PageBreak(), p("Table students", H2), table(students_cols, W),
          p("Table domains", H2), table(domains_cols, W),
          p("Tables departments / employees (RBAC)", H2), table(emp_cols, [4.9 * cm, 2.9 * cm, 3.6 * cm, 5.6 * cm]),
          p("specialisation, organisations and placement keep exactly the columns of the reference UML (see the scripts in section 4). "
            "Specialisation is mapped as a JPA entity; Placement belongs to the placement use cases, so the student entity maps only "
            "its key (placementId) while PostgreSQL enforces the foreign key.")]

story += [p("Business rules backed by the design", H2),
          table([
              ["Rule", "How it is enforced"],
              ["Roll number = prefix + batch + 3-digit sequence (IMT2024001)",
               "Prefix from domains.program (iMTech→IMT, MTech→MT, MS→MS, PhD→PH), year from domains.batch. "
               "UNIQUE(roll_number) guarantees no duplicates."],
              ["A domain cannot exceed its capacity",
               "Admission locks the domain rows of the batch (SELECT … FOR UPDATE), counts students of the domain and compares with domains.capacity."],
              ["One student per e-mail", "UNIQUE(students.email) plus an application check that returns HTTP 409."],
              ["Photograph never stored in the database", "Only photograph_path (VARCHAR) exists; files live in the uploads folder."],
              ["Admin role", "employees.email joined with departments.name = 'Admin'."],
              ["Normal User role", "students.email matches the Google account e-mail."],
          ], [6 * cm, 11 * cm])]

# ------------------------------------------------------------------ 4 implementation
story += [PageBreak(), p("4. Implementation Design – Database Scripts", H1),
          p("The scripts follow the create → alter → insert practice: tables are created first without foreign keys, then all "
            "constraints are added, then seed data is inserted. Run them in this order:"),
          table([
              ["Order", "Script", "Contents"],
              ["0", "create_database.sql", "CREATE DATABASE academic_erp (run once, connected to the postgres database)."],
              ["1", "create_tables.sql", "All CREATE TABLE statements: columns, data types, identity primary keys (no FKs)."],
              ["2", "alter_tables.sql", "UNIQUE, CHECK and FOREIGN KEY constraints (ALTER TABLE … ADD CONSTRAINT) and indexes on FK columns."],
              ["3", "insert_data.sql", "Departments, the Admin employee (login e-mail), domains, specialisations."],
              ["–", "drop_tables.sql", "Helper to reset the schema (children dropped before parents)."],
          ], [1.4 * cm, 3.8 * cm, 11.8 * cm]),
          p("Commands: <font face='Courier'>psql -U postgres -h localhost -f database/create_database.sql</font>, then <font face='Courier'>psql -U postgres -h localhost -d academic_erp -f database/create_tables.sql</font> (and likewise for alter_tables.sql and insert_data.sql). "
            "Hibernate runs with <font face='Courier'>ddl-auto=validate</font>, so the application only checks that the entities match these tables.")]

for name in ["create_database.sql", "create_tables.sql", "alter_tables.sql", "insert_data.sql", "drop_tables.sql"]:
    sql = (SQL_DIR / name).read_text()
    story.append(KeepTogether([p(name, H2), Preformatted(sql, CODE)]) if name == "drop_tables.sql" else p(name, H2))
    if name != "drop_tables.sql":
        story.append(Preformatted(sql, CODE))

doc = SimpleDocTemplate(str(OUT), pagesize=A4, leftMargin=2 * cm, rightMargin=2 * cm, topMargin=1.8 * cm, bottomMargin=2 * cm,
                        title="Academic ERP – Database Design (Student Admission)", author="Academic ERP")
doc.build(story, onFirstPage=footer, onLaterPages=footer)
print("wrote", OUT)
