import { Navigate, Route, Routes } from 'react-router-dom'
import { Analytics } from '@vercel/analytics/react'
import AppLayout from './components/layout/AppLayout'
import AdminLayout from './components/layout/AdminLayout'
import AdminRoute from './routes/AdminRoute'
import ProtectedRoute from './routes/ProtectedRoute'
import HomePage from './pages/HomePage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import FlightsPage from './pages/FlightsPage'
import SeatSelectionPage from './pages/SeatSelectionPage'
import PassengerDetailsPage from './pages/PassengerDetailsPage'
import PaymentPage from './pages/PaymentPage'
import ConfirmationPage from './pages/ConfirmationPage'
import MyBookingsPage from './pages/MyBookingsPage'
import BookingDetailsPage from './pages/BookingDetailsPage'
import ProfilePage from './pages/ProfilePage'
import UnauthorizedPage from './pages/UnauthorizedPage'
import NotFoundPage from './pages/NotFoundPage'
import AdminDashboardPage from './pages/admin/AdminDashboardPage'
import AdminAirlinesPage from './pages/admin/AdminAirlinesPage'
import AdminAirportsPage from './pages/admin/AdminAirportsPage'
import AdminAircraftPage from './pages/admin/AdminAircraftPage'
import AdminFlightsPage from './pages/admin/AdminFlightsPage'
import AdminBookingsPage from './pages/admin/AdminBookingsPage'

export default function App() {
  return (
    <>
      <Routes>
        <Route element={<AppLayout />}>
          <Route index element={<HomePage />} />
          <Route path="login" element={<LoginPage />} />
          <Route path="register" element={<RegisterPage />} />
          <Route path="flights" element={<FlightsPage />} />
          <Route path="flights/:flightId" element={<SeatSelectionPage />} />
          <Route path="flights/:flightId/seats" element={<SeatSelectionPage />} />

          <Route path="booking/:bookingId/passengers" element={<ProtectedRoute><PassengerDetailsPage /></ProtectedRoute>} />
          <Route path="booking/:bookingId/payment" element={<ProtectedRoute><PaymentPage /></ProtectedRoute>} />
          <Route path="booking/:bookingId/confirmation" element={<ProtectedRoute><ConfirmationPage /></ProtectedRoute>} />
          <Route path="my-bookings" element={<ProtectedRoute><MyBookingsPage /></ProtectedRoute>} />
          <Route path="my-bookings/:bookingId" element={<ProtectedRoute><BookingDetailsPage /></ProtectedRoute>} />
          <Route path="profile" element={<ProtectedRoute><ProfilePage /></ProtectedRoute>} />

          <Route path="admin" element={<AdminRoute><AdminLayout /></AdminRoute>}>
            <Route index element={<AdminDashboardPage />} />
            <Route path="airlines" element={<AdminAirlinesPage />} />
            <Route path="airports" element={<AdminAirportsPage />} />
            <Route path="aircraft" element={<AdminAircraftPage />} />
            <Route path="flights" element={<AdminFlightsPage />} />
            <Route path="bookings" element={<AdminBookingsPage />} />
            <Route path="bookings/:bookingId" element={<BookingDetailsPage adminMode />} />
          </Route>

          <Route path="unauthorized" element={<UnauthorizedPage />} />
          <Route path="home" element={<Navigate to="/" replace />} />
          <Route path="*" element={<NotFoundPage />} />
        </Route>
      </Routes>
      <Analytics />
    </>
  )
}
