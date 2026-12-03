
import { BrowserRouter, Routes, Route } from 'react-router-dom'
import './App.css'
import PostList from './post/PostList'
import PostWrite from './post/PostWrite'
import Header from './layouts/Header'
import Main from './layouts/Main'
import PostDetail from './post/PostDetail'

function App() {

  return (
    <BrowserRouter>
      <Header />
      <main className='container pb-5'>
        <Routes>
          <Route path='/' element={<Main />} />
          <Route path='/posts' element={<PostList />} />
          <Route path='/post/new' element={<PostWrite />} />
          <Route path='/posts/:id' element={<PostDetail />} />
        </Routes>
      </main>
    </BrowserRouter>
  )
}

export default App
