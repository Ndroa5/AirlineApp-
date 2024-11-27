package com.firstapplication.app.Model;

import java.io.Serializable;

public class Location implements Serializable
{
    private int Id;
    private String Name;

    public Location(){

    }

  public int getId() {
    return Id;
  }

  public void setId(int id) {
    Id = id;
  }

  @Override
  public String toString() {
    return Name;
  }

  public String getName() {
    return Name;
  }

  public void setName(String name) {
    Name = name;
  }
}
