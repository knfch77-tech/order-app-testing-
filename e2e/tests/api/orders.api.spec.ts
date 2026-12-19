import { test, expect } from '@playwright/test';

test.describe('Orders API Tests', () => {

  test('should create an order successfully', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: '1',
        quantity: 2,
        unitPrice: 10
      }
    });

    expect(response.status()).toBe(201);

    const order = await response.json();

    expect(order.id).toBeTruthy();
    expect(order.customerId).toBe('1');
    expect(order.quantity).toBe(2);
    expect(order.unitPrice).toBe(10);
    expect(order.total).toBe(20);
    expect(order.status).toBe('PAID');
  });

  test('should reject zero quantity', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: '1',
        quantity: 0,
        unitPrice: 10
      }
    });

    expect(response.status()).toBe(400);
  });

  test('should reject negative quantity', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: '1',
        quantity: -2,
        unitPrice: 10
      }
    });

    expect(response.status()).toBe(400);
  });

  test('should reject zero unit price', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: '1',
        quantity: 2,
        unitPrice: 0
      }
    });

    expect(response.status()).toBe(400);
  });

  test('should reject blank customer ID', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: '',
        quantity: 2,
        unitPrice: 10
      }
    });

    expect(response.status()).toBe(400);
  });

  test('should get an existing order', async ({ request }) => {
    const createResponse = await request.post('/api/orders', {
      data: {
        customerId: '1',
        quantity: 2,
        unitPrice: 10
      }
    });

    expect(createResponse.status()).toBe(201);

    const createdOrder = await createResponse.json();

    const response = await request.get(`/api/orders/${createdOrder.id}`);

    expect(response.status()).toBe(200);

    const order = await response.json();

    expect(order.id).toBe(createdOrder.id);
    expect(order.customerId).toBe('1');
  });

  test('should return 404 for a non-existing order', async ({ request }) => {
    const response = await request.get('/api/orders/non-existing-order-id');

    expect(response.status()).toBe(404);
  });

});