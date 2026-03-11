import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { Toaster } from 'react-hot-toast';

// Layout
import MainLayout from './components/Layout/MainLayout';

// Pages
import Login from './pages/Login';
import AdminDashboard from './pages/Admin/AdminDashboard';
import VocabularyBank from './pages/Admin/VocabularyBank';
import TeacherDashboard from './pages/Teacher/TeacherDashboard';
import AIAssistant from './pages/Teacher/AIAssistant';
import MyClasses from './pages/Teacher/MyClasses';
import ClassroomDetail from './pages/Teacher/ClassroomDetail';
import MyTests from './pages/Teacher/MyTests';
import QuestionBank from './pages/Teacher/QuestionBank';
import QuestionStatistics from './pages/Teacher/QuestionStatistics';
import AutoTestGeneration from './pages/Teacher/AutoTestGeneration';
import ManualTestCreation from './pages/Teacher/ManualTestCreation';
import TestDetail from './pages/Teacher/TestDetail';
import TestEdit from './pages/Teacher/TestEdit';
import ManageSubjects from './pages/Teacher/ManageSubjects';
import ManageLessons from './pages/Teacher/ManageLessons';
import EnrollmentRequests from './pages/Teacher/EnrollmentRequests';
import StudentDashboard from './pages/Student/StudentDashboard';
import Lessons from './pages/Student/Lessons';
import MyClassrooms from './pages/Student/MyClassrooms';
import TakeTest from './pages/Student/TakeTest';
import StudentTakeTest from './pages/Student/StudentTakeTest';
import TestResult from './pages/Student/TestResult';
import StudentTestResult from './pages/Student/StudentTestResult';
import VocabularyReview from './pages/Student/VocabularyReview';
import DailyLearning from './pages/Student/DailyLearning';
import ReviewSession from './pages/Student/ReviewSession';
import VocabularyProgress from './pages/Student/VocabularyProgress';
import ManageUsers from './pages/Admin/ManageUsers';
import ManageQuestions from './pages/Admin/ManageQuestions';
import ManageClassrooms from './pages/Admin/ManageClassrooms';
import AdminManageSubjects from './pages/Admin/ManageSubjects';

// Protected Route Component
const ProtectedRoute = ({ children, allowedRoles }) => {
  const { user, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="loading-spinner"></div>
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <Navigate to="/unauthorized" replace />;
  }

  return <MainLayout>{children}</MainLayout>;
};

function AppRoutes() {
  const { user } = useAuth();

  // Helper function to get default route based on role
  const getDefaultRoute = (role) => {
    switch (role) {
      case 'SUPER_ADMIN':
        return '/admin';
      case 'TEACHER':
        return '/teacher';
      case 'STUDENT':
        return '/student';
      default:
        return '/login';
    }
  };

  return (
    <Routes>
      <Route
        path="/login"
        element={user ? <Navigate to={getDefaultRoute(user.role)} replace /> : <Login />}
      />

      {/* Admin Routes */}
      <Route
        path="/admin"
        element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <AdminDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/users"
        element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <ManageUsers />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/vocabulary"
        element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <VocabularyBank />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/questions"
        element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <ManageQuestions />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/classrooms"
        element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <ManageClassrooms />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/subjects"
        element={
          <ProtectedRoute allowedRoles={['SUPER_ADMIN']}>
            <AdminManageSubjects />
          </ProtectedRoute>
        }
      />

      {/* Teacher Routes */}
      <Route
        path="/teacher"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <TeacherDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/ai-assistant"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <AIAssistant />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/classes"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <MyClasses />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/classes/:id"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <ClassroomDetail />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/enrollment-requests"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <EnrollmentRequests />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/tests"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <MyTests />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/questions"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <QuestionBank />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/statistics"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <QuestionStatistics />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/tests/auto-generate"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <AutoTestGeneration />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/tests/manual-create"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <ManualTestCreation />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/tests/:id"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <TestDetail />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/tests/:id/edit"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <TestEdit />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/subjects"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <ManageSubjects />
          </ProtectedRoute>
        }
      />
      <Route
        path="/teacher/lessons"
        element={
          <ProtectedRoute allowedRoles={['TEACHER', 'SUPER_ADMIN']}>
            <ManageLessons />
          </ProtectedRoute>
        }
      />

      {/* Student Routes */}
      <Route
        path="/student"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <StudentDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/classrooms"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <MyClassrooms />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/tests"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <TakeTest />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/take-test/:testId"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <StudentTakeTest />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/results/:submissionId"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <TestResult />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/test-result/:submissionId"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <StudentTestResult />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/lessons"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <Lessons />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/vocabulary"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <VocabularyReview />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/vocabulary/daily-learning"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <DailyLearning />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/vocabulary/review-session"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <ReviewSession />
          </ProtectedRoute>
        }
      />
      <Route
        path="/student/vocabulary/progress"
        element={
          <ProtectedRoute allowedRoles={['STUDENT', 'SUPER_ADMIN']}>
            <VocabularyProgress />
          </ProtectedRoute>
        }
      />

      {/* Default Route */}
      <Route path="/" element={<Navigate to="/login" replace />} />
      
      {/* 404 */}
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Toaster 
          position="top-right"
          toastOptions={{
            // Default options for all toasts
            duration: 4000,
            style: {
              background: '#fff',
              color: '#363636',
              padding: '16px',
              borderRadius: '8px',
              boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)',
            },
            // Success toast styling
            success: {
              duration: 3000,
              iconTheme: {
                primary: '#10b981',
                secondary: '#fff',
              },
            },
            // Error toast styling
            error: {
              duration: 5000,
              iconTheme: {
                primary: '#ef4444',
                secondary: '#fff',
              },
            },
            // Loading toast styling
            loading: {
              iconTheme: {
                primary: '#3b82f6',
                secondary: '#fff',
              },
            },
          }}
        />
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
