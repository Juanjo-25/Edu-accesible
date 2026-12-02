import { Route, Routes } from 'react-router-dom'
import Layout from './components/layout/Layout.jsx'
import ProtectedRoute from './components/routing/ProtectedRoute.jsx'
import PublicOnlyRoute from './components/routing/PublicOnlyRoute.jsx'
import HomePage from './pages/HomePage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import RegistroPage from './pages/RegistroPage.jsx'
import AsignaturasPage from './pages/AsignaturasPage.jsx'
import AsignaturaDetallePage from './pages/AsignaturaDetallePage.jsx'
import PerfilPage from './pages/PerfilPage.jsx'
import ModeracionPage from './pages/ModeracionPage.jsx'
import AdminPage from './pages/AdminPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'
import { ROLES } from './utils/roles.js'

/**
 * Mapa de URLs únicas de la plataforma.
 *  /                  Home
 *  /login, /registro  Autenticación (redirige según rol si ya hay sesión)
 *  /asignaturas       Catálogo con filtro en cascada
 *  /asignaturas/:id   Detalle: materiales, quiz IA y asesores
 *  /perfil            Cualquier usuario autenticado
 *  /moderacion        SUB_ADMIN y ADMIN_JEFE (jerarquía)
 *  /admin             Solo ADMIN_JEFE
 */
export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<HomePage />} />

        <Route element={<PublicOnlyRoute />}>
          <Route path="login" element={<LoginPage />} />
          <Route path="registro" element={<RegistroPage />} />
        </Route>

        <Route path="asignaturas" element={<AsignaturasPage />} />
        <Route path="asignaturas/:id" element={<AsignaturaDetallePage />} />

        <Route element={<ProtectedRoute />}>
          <Route path="perfil" element={<PerfilPage />} />
        </Route>

        <Route element={<ProtectedRoute roles={[ROLES.SUB_ADMIN]} />}>
          <Route path="moderacion" element={<ModeracionPage />} />
        </Route>

        <Route element={<ProtectedRoute roles={[ROLES.ADMIN_JEFE]} />}>
          <Route path="admin" element={<AdminPage />} />
        </Route>

        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
