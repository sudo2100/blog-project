import { Link } from "react-router-dom";

const Main = () => {

  return(
    <div className="text-center py-4">
      <p className="lead">Blog Project</p>
      <div className="d-flex justify-content-center gap-2 mt-4">
        <Link to='/posts' className="btn btn-primary">글목록</Link>
        <Link to='/post/new' className="btn btn-primary">글등록</Link>
      </div>
    </div>
  )
}

export default Main;