export type Status = 'ACTIVE' | 'DISABLE';
export type Role = 'ADMIN' | 'PROFESSOR' | 'STUDENT';
export type EnrollmentStatus = 'ENROLLED' | 'COMPLETED' | 'DROPPED';

export interface UserProfile {
  id: number;
  name: string;
  email: string;
  role: Role;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: UserProfile;
}

export interface Address {
  id?: number;
  street: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;
}

export interface Person {
  id: number;
  name: string;
  phoneNumber: string;
  emailAddress: string;
  status: Status;
  addresses: Address[];
  createdAt?: string;
  updatedAt?: string;
}

export interface Student extends Person {
  studentNumber: string;
  photo?: string | null;
}

export interface Professor extends Person {
  salary: number;
}

export interface StudentRequest {
  name: string;
  phoneNumber: string;
  emailAddress: string;
  studentNumber: string;
  photo?: string | null;
  addresses: Address[];
}

export interface ProfessorRequest {
  name: string;
  phoneNumber: string;
  emailAddress: string;
  salary: number;
  addresses: Address[];
}

export interface Course {
  id: number;
  code: string;
  title: string;
  description?: string | null;
  credits: number;
  maxCapacity: number;
  enrolledCount: number;
  availableSeats: number;
  occupancyRate: number;
  semester: string;
  status: Status;
  professorId?: number | null;
  professorName?: string | null;
  createdAt?: string;
  updatedAt?: string;
}

export interface CourseRequest {
  code: string;
  title: string;
  description?: string | null;
  credits: number;
  maxCapacity: number;
  semester: string;
  professorId?: number | null;
}

export interface Enrollment {
  id: number;
  studentId: number;
  studentName: string;
  studentNumber: string;
  courseId: number;
  courseCode: string;
  courseTitle: string;
  status: EnrollmentStatus;
  grade?: number | null;
  enrolledAt: string;
  updatedAt: string;
}

export interface CourseOccupancyItem {
  id: number;
  code: string;
  title: string;
  professorName: string;
  enrolledCount: number;
  maxCapacity: number;
  occupancyRate: number;
}

export interface DashboardSummary {
  activeStudents: number;
  totalStudents: number;
  activeProfessors: number;
  activeCourses: number;
  activeEnrollments: number;
  averageOccupancyRate: number;
  averageGrade: number;
  topCourses: CourseOccupancyItem[];
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}
