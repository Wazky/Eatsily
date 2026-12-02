import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { createBrowserRouter, RouterProvider } from 'react-router-dom'
// CSS
import './styles/index.css';
// Bootstrap (CSS, ICONS and JS)
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap-icons/font/bootstrap-icons.css';
import 'bootstrap/dist/js/bootstrap.bundle.min.js';
// i18n
import './utils/i18n.js';

import { AuthProvider } from './features/auth/context/AuthContext.jsx'
import { ROUTES } from './constants/routes.js'
import ProtectedRoute from './routes/ProtectedRoute.jsx'
import LoginPage from './features/auth/pages/LoginPage.jsx'
import RegisterPage from './features/auth/pages/RegisterPage.jsx'
import ErrorPage from './pages/ErrorPage.jsx'
import HomePage from './pages/HomePage.jsx';
import OwnProfileRedirect from './features/profile/pages/OwnProfileRedirect.jsx';
import SettingsPage from './pages/SettingsPage.jsx';
import RecipeListPage from './features/recipes/pages/RecipeListPage.jsx';
import MyRecipesPage from './features/recipes/pages/MyRecipesPage.jsx';
import RecipeCreatePage from './features/recipes/pages/RecipeCreatePage.jsx';
import RecipeDetailPage from './features/recipes/pages/RecipeDetailPage.jsx';
import RecipeEditPage from './features/recipes/pages/RecipeEditPage.jsx';
import RecipeAddTranslationPage from './features/recipes/pages/RecipeAddTranslationPage.jsx';
import MyLibrariesPage from './features/library/pages/MyLibrariesPage.jsx';
import LibraryDetailPage from './features/library/pages/LibraryDetailPage.jsx';
import UserProfilePage from './features/profile/pages/UserProfilePage.jsx';

const router = createBrowserRouter([
  {
    path: ROUTES.LOGIN,
    element: <LoginPage />,
    errorElement: <ErrorPage />
  },
  {
    path: ROUTES.REGISTER,
    element: <RegisterPage />,
    errorElement: <ErrorPage />
  },
  {
    path: ROUTES.HOME,
    element: <ProtectedRoute />,
    children: [
      { path: ROUTES.HOME, element: <HomePage /> },
      { path: ROUTES.PROFILE, element: <OwnProfileRedirect /> },
      { path: ROUTES.SETTINGS, element: <SettingsPage /> },

      // Recipes
      { path: ROUTES.RECIPES , element: <RecipeListPage />},
      { path: ROUTES.MY_RECIPES , element: <MyRecipesPage />},
      { path: ROUTES.RECIPE_DETAIL , element: <RecipeDetailPage />},
      { path: ROUTES.RECIPE_CREATE , element: <RecipeCreatePage />},
      { path: ROUTES.RECIPE_EDIT , element: <RecipeEditPage />},
      { path: ROUTES.RECIPE_ADD_TRANSLATION , element: <RecipeAddTranslationPage />},

      // Library
      { path: ROUTES.LIBRARIES , element: <MyLibrariesPage />},
      { path: ROUTES.LIBRARY_DETAIL , element: <LibraryDetailPage />},

      // User
      {path: ROUTES.USER, element: <UserProfilePage />},
    ],
  },
])

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <AuthProvider>
      <RouterProvider router={router} />
    </AuthProvider>
  </StrictMode>,
)
