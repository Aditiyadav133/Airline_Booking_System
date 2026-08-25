import { Outlet } from 'react-router-dom'
import Navbar from './Navbar'
import Footer from './Footer'

export default function AppLayout() {
  return (
    <div className="min-h-screen bg-[#f7f9fc]">
      <Navbar />
      <main><Outlet /></main>
      <Footer />
    </div>
  )
}
