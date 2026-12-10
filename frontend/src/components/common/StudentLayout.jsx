import { BookOpen, History, LayoutDashboard } from 'lucide-react';
import { PortalLayout } from './PortalLayout';

const STUDENT_NAV_ITEMS = [
  { to: '/student/dashboard', label: 'Dashboard', icon: LayoutDashboard, end: true },
  { to: '/student/exams', label: 'Available Exams', icon: BookOpen },
  { to: '/student/history', label: 'Exam History', icon: History },
];

export function StudentLayout({ title, subtitle, children }) {
  return (
    <PortalLayout
      title={title}
      subtitle={subtitle}
      navItems={STUDENT_NAV_ITEMS}
      roleLabel="Student Portal"
    >
      {children}
    </PortalLayout>
  );
}

