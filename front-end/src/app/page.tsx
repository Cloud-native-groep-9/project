import { redirect } from 'next/navigation';

export default function HomePage() {
  // Redirect to dashboard for authenticated users (checked server-side)
  redirect('/dashboard');
}
