package com.bancaapple.dao.impl;

import com.bancaapple.dao.NotificaDAO;
import com.bancaapple.entity.Notifica;
import java.util.*;

public class NotificaDAOImpl implements NotificaDAO {
    public NotificaDAOImpl() {}
    
    @Override
    public Notifica save(Notifica notifica) { return notifica; }
    
    @Override
    public Optional<Notifica> findById(Long id) { return Optional.empty(); }
    
    @Override
    public List<Notifica> findByUserId(Long userId) { return new ArrayList<>(); }
    
    @Override
    public List<Notifica> findUnreadByUserId(Long userId) { return new ArrayList<>(); }
    
    @Override
    public boolean markAsRead(Long id) { return false; }
    
    @Override
    public int markAllAsRead(Long userId) { return 0; }
    
    @Override
    public boolean delete(Long id) { return false; }
    
    @Override
    public int deleteOlderThan(int days) { return 0; }
}
