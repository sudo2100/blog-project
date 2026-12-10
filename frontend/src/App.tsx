import { BrowserRouter, Routes, Route } from 'react-router-dom'
import './App.css'
import PostList from './post/PostList'
import PostWrite from './post/PostWrite'
import Header from './layouts/Header'
import Main from './layouts/Main'
import PostDetail from './post/PostDetail'
import PostEdit from './post/PostEdit'
import AuthProvider from './auth/AuthProvider'
import Login from './auth/Login'
import Signup from './auth/Signup'
import RequireAuth from './auth/RequireAuth'
import RequireAdmin from './admin/RequireAdmin'
import AdminPage from './admin/AdminPage'

function App() {

  return (
    <AuthProvider>
      <BrowserRouter>
        <Header />
        <main className='container pb-5'>
          <Routes>
            <Route path='/' element={<Main />} />
            <Route path='/login' element={<Login />} />
            <Route path='/signup' element={<Signup />} />
            <Route path='/posts' element={<PostList />} />
            <Route path='/post/new' element={<RequireAuth><PostWrite /></RequireAuth>} />
            <Route path='/posts/:id' element={<PostDetail />} />
            <Route path='/posts/:id/edit' element={<RequireAuth><PostEdit /></RequireAuth>} />
            <Route path='/admin' element={<RequireAdmin><AdminPage /></RequireAdmin>} />
          </Routes>
        </main>
      </BrowserRouter>
    </AuthProvider>
  )
}

export default App
