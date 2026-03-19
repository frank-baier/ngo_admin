import { useState, useEffect } from 'react'
import { Routes, Route, Navigate } from 'react-router-dom'
import { Layout } from '@/components/layout'
import {
  Dashboard,
  LoginPage,
  SpenderList,
  SpendenList,
  KinderList,
  PatenschaftenList,
  Kontenplan,
  Buchungen,
  Bilanz,
  GuV,
} from '@/pages'
import { authApi } from '@/api/client'
import type { Benutzer } from '@/types'

function App() {
  const [user, setUser] = useState<Benutzer | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const checkAuth = async () => {
      if (authApi.isAuthenticated()) {
        try {
          const currentUser = await authApi.getCurrentUser()
          setUser(currentUser)
        } catch {
          authApi.logout()
        }
      }
      setLoading(false)
    }
    checkAuth()
  }, [])

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary mx-auto"></div>
          <p className="mt-4 text-gray-600">Laden...</p>
        </div>
      </div>
    )
  }

  if (!user) {
    return <LoginPage onLogin={setUser} />
  }

  return (
    <Layout user={user} setUser={setUser}>
      <Routes>
        <Route path="/" element={<Dashboard />} />
        <Route path="/spender" element={<SpenderList />} />
        <Route path="/spenden" element={<SpendenList />} />
        <Route path="/kinder" element={<KinderList />} />
        <Route path="/patenschaften" element={<PatenschaftenList />} />
        <Route path="/buchhaltung/konten" element={<Kontenplan />} />
        <Route path="/buchhaltung/buchungen" element={<Buchungen />} />
        <Route path="/berichte/bilanz" element={<Bilanz />} />
        <Route path="/berichte/guv" element={<GuV />} />
        <Route path="/login" element={<Navigate to="/" replace />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Layout>
  )
}

export default App
