import React, { useState } from 'react'

const Register = () => {

    const [fullName,setFullName] = useState("");
    const[email,setEmail] = useState("");
    const[password,setPassword] = useState("");
    const[message,setMessage] = useState("");

    const handleRegister = async (e) => {
        e.preventDefault();
        try{
            const res = await fetch("http://localhost:8080/auth/signup",{
                method:"POST",
                headers:{"Content-type":"application/json"},
                body: JSON.stringify({fullName,email,password}),
            });
            const data = await res.json();
            if(res.ok){
                setMessage("Register Success! JWT: "+data.jwt);
            }else{
                setMessage(data.message || "Register failed");
            }
        }catch(err){
            console.log(err);
            setMessage("Error connecting to server");
        }
    }

  return (
    <div>
        <form onSubmit={handleRegister}>
            <h2>Register</h2>
            <input type="text" 
                placeholder='Full Name'
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
            /><br/><br/>
            <input type="email"
                placeholder='Email'
                value={email}
                onChange={(e) => setEmail(e.target.value)}
            /><br/><br/>
            <input type="password"
                placeholder='Password'
                value={password}
                onChange={(e) => setPassword(e.target.value)}
            /><br/><br/>
            <button type='submit'>
                Register
            </button><br/><br/>
            {message && <p>{message}</p>}
        </form>
    </div>
  )
}

export default Register