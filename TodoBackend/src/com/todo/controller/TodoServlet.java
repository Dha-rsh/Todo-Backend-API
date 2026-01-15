
package com.todo.controller;
import com.todo.model.Todo;
import com.todo.db.DBConnection;

import java.io.IOException;
import java.sql.*;
import java.util.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.google.gson.Gson;


public class TodoServlet extends HttpServlet
{
    private Gson gson=new Gson();
    protected void doGet(HttpServletRequest req,HttpServletResponse res)
    throws ServletException, IOException{
        res.setContentType("application/json");
        List<Todo> list=new ArrayList<>();
        try(Connection con=DBConnection.getConnection())
        {
            PreparedStatement ps=con.prepareStatement(
                "select * from todo"
            );
            ResultSet rs=ps.executeQuery();
            while(rs.next())
            {
                Todo t=new Todo();
                t.setId(rs.getInt("id"));
                t.setTitle(rs.getString("title"));
                t.setDescription(rs.getString("descrip"));
                t.setCompleted(rs.getString("completed"));
                list.add(t);
            }
            res.getWriter().write(gson.toJson(list));
        }catch(Exception e)
        {
            e.printStackTrace();
            res.setStatus(500);
            res.getWriter().write("error");
        }

    }
    protected void doPost(HttpServletRequest req,HttpServletResponse res)
    throws ServletException, IOException{
        Todo todo=gson.fromJson(req.getReader(),Todo.class);
        try(Connection con=DBConnection.getConnection())
        {
            PreparedStatement ps=con.prepareStatement(
                "insert into todo(title,descrip,completed) values (?,?,?)");
                ps.setString(1,todo.getTitle());
                ps.setString(2,todo.getDescription());
                ps.setString(3,todo.getCompleted());
                ps.executeUpdate();
                res.getWriter().write("todo added");

            }catch(Exception e)
            {
                e.printStackTrace();
                res.setStatus(500);
                res.getWriter().write("insert failed"); 
            }

    }
}