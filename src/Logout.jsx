import React, { useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
<button onClick={() => navigate("/logout")}>Logout</button>
const Logout = () => {
    const navigate = useNavigate();

    useEffect(()=>{
        localStorage.removeItem("token");
        localStorage.removeItem("role");
        navigate("/login")
    },[navigate])
  return (
    <div>
        <p>Logging out...</p>
    </div>
  )
}

export default Logout