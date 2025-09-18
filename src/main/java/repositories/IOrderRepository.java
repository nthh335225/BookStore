package repositories;

import models.Order;

public interface IOrderRepository {
    public void create(Order order);
    public void update(Order order);
}
