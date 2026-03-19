import { useState, createContext, useContext, type ReactNode } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import {
  Home, Users, Heart, Gift, Briefcase, Calculator,
  FileText, LogOut, Menu, X, ChevronDown
} from 'lucide-react'
import { authApi } from '@/api/client'
import { cn } from '@/utils'
import type { Benutzer } from '@/types'

interface AuthContextType {
  user: Benutzer | null
  setUser: (user: Benutzer | null) => void
  logout: () => void
}

const AuthContext = createContext<AuthContextType | null>(null)

export const useAuth = () => {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider')
  }
  return context
}

interface LayoutProps {
  children: ReactNode
  user: Benutzer | null
  setUser: (user: Benutzer | null) => void
}

const navItems = [
  { path: '/', label: 'Dashboard', icon: Home },
  { path: '/spender', label: 'Spender', icon: Users },
  { path: '/spenden', label: 'Spenden', icon: Gift },
  { path: '/kinder', label: 'Kinder', icon: Heart },
  { path: '/patenschaften', label: 'Patenschaften', icon: Heart },
  { path: '/projekte', label: 'Projekte', icon: Briefcase },
  {
    label: 'Buchhaltung',
    icon: Calculator,
    children: [
      { path: '/buchhaltung/konten', label: 'Kontenplan' },
      { path: '/buchhaltung/buchungen', label: 'Buchungen' },
    ],
  },
  {
    label: 'Berichte',
    icon: FileText,
    children: [
      { path: '/berichte/bilanz', label: 'Bilanz' },
      { path: '/berichte/guv', label: 'GuV' },
    ],
  },
]

export function Layout({ children, user, setUser }: LayoutProps) {
  const [sidebarOpen, setSidebarOpen] = useState(true)
  const [expandedMenus, setExpandedMenus] = useState<string[]>([])
  const location = useLocation()
  const navigate = useNavigate()

  const logout = () => {
    authApi.logout()
    setUser(null)
    navigate('/login')
  }

  const toggleMenu = (label: string) => {
    setExpandedMenus(prev =>
      prev.includes(label)
        ? prev.filter(l => l !== label)
        : [...prev, label]
    )
  }

  return (
    <AuthContext.Provider value={{ user, setUser, logout }}>
      <div className="min-h-screen bg-gray-50">
        {/* Sidebar */}
        <aside
          className={cn(
            "fixed inset-y-0 left-0 z-50 flex flex-col bg-white border-r transition-all duration-300",
            sidebarOpen ? "w-64" : "w-16"
          )}
        >
          {/* Logo */}
          <div className="flex items-center justify-between h-16 px-4 border-b">
            {sidebarOpen && (
              <span className="text-lg font-semibold text-primary">
                Uganda Kinderhilfe
              </span>
            )}
            <button
              onClick={() => setSidebarOpen(!sidebarOpen)}
              className="p-2 rounded-md hover:bg-gray-100"
            >
              {sidebarOpen ? <X size={20} /> : <Menu size={20} />}
            </button>
          </div>

          {/* Navigation */}
          <nav className="flex-1 overflow-y-auto p-4">
            <ul className="space-y-1">
              {navItems.map((item) => {
                const Icon = item.icon
                const isActive = 'path' in item && location.pathname === item.path
                const hasChildren = 'children' in item && item.children
                const isExpanded = expandedMenus.includes(item.label)

                if (hasChildren) {
                  return (
                    <li key={item.label}>
                      <button
                        onClick={() => toggleMenu(item.label)}
                        className={cn(
                          "flex items-center w-full gap-3 px-3 py-2 rounded-md text-gray-700 hover:bg-gray-100",
                          !sidebarOpen && "justify-center"
                        )}
                      >
                        <Icon size={20} />
                        {sidebarOpen && (
                          <>
                            <span className="flex-1 text-left">{item.label}</span>
                            <ChevronDown
                              size={16}
                              className={cn("transition-transform", isExpanded && "rotate-180")}
                            />
                          </>
                        )}
                      </button>
                      {sidebarOpen && isExpanded && (
                        <ul className="ml-8 mt-1 space-y-1">
                          {item.children.map((child) => (
                            <li key={child.path}>
                              <Link
                                to={child.path}
                                className={cn(
                                  "block px-3 py-2 rounded-md text-sm",
                                  location.pathname === child.path
                                    ? "bg-primary/10 text-primary font-medium"
                                    : "text-gray-600 hover:bg-gray-100"
                                )}
                              >
                                {child.label}
                              </Link>
                            </li>
                          ))}
                        </ul>
                      )}
                    </li>
                  )
                }

                return (
                  <li key={item.path}>
                    <Link
                      to={item.path!}
                      className={cn(
                        "flex items-center gap-3 px-3 py-2 rounded-md",
                        isActive
                          ? "bg-primary/10 text-primary font-medium"
                          : "text-gray-700 hover:bg-gray-100",
                        !sidebarOpen && "justify-center"
                      )}
                    >
                      <Icon size={20} />
                      {sidebarOpen && <span>{item.label}</span>}
                    </Link>
                  </li>
                )
              })}
            </ul>
          </nav>

          {/* User */}
          <div className="border-t p-4">
            <div className={cn("flex items-center gap-3", !sidebarOpen && "justify-center")}>
              <div className="w-8 h-8 rounded-full bg-primary/20 flex items-center justify-center text-primary font-medium">
                {user?.vorname?.charAt(0)}{user?.nachname?.charAt(0)}
              </div>
              {sidebarOpen && (
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium truncate">
                    {user?.vorname} {user?.nachname}
                  </p>
                  <p className="text-xs text-gray-500 truncate">{user?.rolle}</p>
                </div>
              )}
              <button
                onClick={logout}
                className="p-2 rounded-md text-gray-500 hover:bg-gray-100"
                title="Abmelden"
              >
                <LogOut size={18} />
              </button>
            </div>
          </div>
        </aside>

        {/* Main content */}
        <main
          className={cn(
            "transition-all duration-300",
            sidebarOpen ? "ml-64" : "ml-16"
          )}
        >
          <div className="p-8">
            {children}
          </div>
        </main>
      </div>
    </AuthContext.Provider>
  )
}
