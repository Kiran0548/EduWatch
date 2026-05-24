# Odisha Seed Batch 1 Sources

This batch seeds verified Odisha institutions and faculty names into the app.

## Scope

- State: Odisha
- Universities: Utkal University, Biju Patnaik University of Technology
- Colleges:
  - Buxi Jagabandhu Bidyadhar Autonomous College, Bhubaneswar
  - Banki College (Autonomous), Banki
  - Udayanath Autonomous College of Science and Technology, Adaspur
  - College of IT & Management Education, Bhubaneswar

## Bulk College Expansion

- `V8__odisha_utkal_bulk_colleges.sql` expands the Odisha college catalog using the official Utkal University affiliation PDFs.
- This batch is college-directory oriented.
- It adds a larger list of Odisha colleges, especially across:
  - Cuttack
  - Khordha
  - autonomous colleges from other Utkal-affiliated Odisha districts
- It does not add teacher records for every new college yet.

## Source Notes

- Utkal University autonomous-college list:
  - https://utkaluniversity.ac.in/wp-content/uploads/2022/06/Autonomous-Colleges-1.pdf
  - Used to verify that Banki College, Udayanath Autonomous College of Science and Technology, and Buxi Jagabandhu Bidyadhar Autonomous College are affiliated under Utkal University.

- B.J.B. Autonomous College:
  - https://bjbcollege.in/about/
  - https://bjbcollege.in/faculty/
  - Used for institution name, Bhubaneswar location, Utkal affiliation, Anthropology faculty names, and designations.

- Banki College (Autonomous):
  - https://www.bankicollege.ac.in/home/about
  - https://www.bankicollege.ac.in/home/english
  - Used for institution name, Cuttack location, and English faculty names/designations.

- Udayanath Autonomous College of Science and Technology:
  - https://udayanathcollege.ac.in/contact.php
  - https://udayanathcollege.ac.in/department.php?did=1
  - Used for institution name, Adaspur/Cuttack location, and Botany faculty names/designations.

- Biju Patnaik University of Technology:
  - https://www.bput.ac.in/home.html
  - Used for university name and Rourkela address.

- College of IT & Management Education:
  - https://www.cime.ac.in/
  - https://www.cime.ac.in/faculty.php
  - https://www.cime.ac.in/pages/who-is-who
  - Used for institution name, Bhubaneswar location, BPUT constituent-college status, and MBA/MCA faculty names/designations.

## Email Handling

The application requires a unique email for every teacher account. Several official college sites publish faculty names and roles but do not expose a reliable machine-readable per-teacher email address, or they obfuscate addresses in a way that is not safe to seed automatically.

For that reason, this batch stores:

- real institution names
- real faculty names
- real faculty roles/designations where published
- internal alias emails under `@odisha.seed.efs.local`

Those alias emails are system identifiers for login/data integrity, not a claim that the aliases are the faculty members' public contact addresses.

### Batch 2: Bulk Expansion (Universities & Major Colleges)
- **Status**: Seeded in `V9__odisha_bulk_universities_and_colleges.sql`
- **Universities added**:
    - Sambalpur University
    - Berhampur University
    - Fakir Mohan University
    - Maharaja Sriram Chandra Bhanja Deo University (MSCB)
    - Ravenshaw University
    - Rama Devi Women's University
    - Rajendra University
    - Maa Manikeshwari University
    - Gangadhar Meher University
    - Khallikote Unitary University
    - Dharani Dhar University
    - Vikram Dev University
    - Indira Gandhi Institute of Technology (IGIT)
    - Central University of Odisha
    - IIT Bhubaneswar
    - AIIMS Bhubaneswar
    - NIT Rourkela
    - NISER
    - KIIT University
    - SOA University
    - CV Raman Global University
    - Xavier University
    - Shree Jagannath Sanskrit University
    - Central Sanskrit University
    - Odia University
    - GIET University
    - NIST University
    - Centurion University
    - DRIEMS University
    - Sri Sri University
    - Madhusudan Law University
    - National Law University Odisha
    - Odisha State Open University (OSOU)
- **Coverage**: All 30 districts of Odisha with at least 2-5 prominent institutions each.
- **Source**: User provided official affiliation and classification lists.

## Verification Checklist
- [x] State/District IDs mapped (Odisha: `f8f44983-9a24-4b82-bf40-830bfa889504`)
- [x] University UUIDs generated and linked
- [x] College UUIDs generated and linked to Districts
- [x] Institutional hierarchy maintained (Unitary vs Affiliated)
- [ ] Faculty data mapping (Pending for Batch 3)
