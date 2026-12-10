import { BarChart3, BookOpenCheck, LayoutDashboard, ListChecks, Users } from 'lucide-react';
import { PortalLayout } from './PortalLayout';

const ADMIN_NAV_ITEMS = [
  { to: '/admin/dashboard', label: 'Dashboard', icon: LayoutDashboard, end: true },
  { to: '/admin/exams', label: 'Examinations', icon: BookOpenCheck },
  { to: '/admin/questions', label: 'Question Bank', icon: ListChecks },
  { to: '/admin/students', label: 'Students', icon: Users },
  { to: '/admin/reports', label: 'Reports & Analytics', icon: BarChart3 },
];

export function AdminLayout({ title, subtitle, children }) {
  return (
    <PortalLayout
      title={title}
      subtitle={subtitle}
      navItems={ADMIN_NAV_ITEMS}
      roleLabel="Admin Portal"
    >
      {children}
    </PortalLayout>
  );
}

