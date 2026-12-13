
const KEYS = {
  account: 'hk-demo-account',
  products: 'hk-demo-products',
  customers: 'hk-demo-customers',
  history: 'hk-demo-history',
}

const read = (key, fallback = null) => {
  const value = localStorage.getItem(key)
  return value ? JSON.parse(value) : fallback
}

const save = (key, value) => {
  localStorage.setItem(key, JSON.stringify(value))
  return value
}

const demoProducts = [
  { id: 1, name: 'Basmati Rice', price: 280, stock: 45 },
  { id: 2, name: 'Cooking Oil', price: 550, stock: 4 },
  { id: 3, name: 'Sugar', price: 160, stock: 30 },
  { id: 4, name: 'Tea Pack', price: 1200, stock: 12 },
  { id: 5, name: 'Wheat Flour', price: 180, stock: 3 },
]

const demoCustomers = [
  {
    id: 1,
    name: 'Ahmed Khan',
    total: 7800,
    paid: 3000,
    balance: 4800,
    products: 'Basmati Rice × 20, Cooking Oil × 4',
  },
  {
    id: 2,
    name: 'Usman Ali',
    total: 4200,
    paid: 2000,
    balance: 2200,
    products: 'Sugar × 10, Tea Pack × 1',
  },
  {
    id: 3,
    name: 'Bilal Ahmed',
    total: 2500,
    paid: 2500,
    balance: 0,
    products: 'Wheat Flour × 5',
  },
]

const demoHistory = [
  {
    dateTime: new Date().toISOString(),
    action: 'PURCHASE',
    name: 'Ahmed Khan',
    details: 'Purchased Basmati Rice',
    amount: 5600,
  },
  {
    dateTime: new Date(Date.now() - 3600000).toISOString(),
    action: 'PAYMENT',
    name: 'Usman Ali',
    details: 'Payment received',
    amount: 2000,
  },
  {
    dateTime: new Date(Date.now() - 7200000).toISOString(),
    action: 'PRODUCT_ADDED',
    name: 'Cooking Oil',
    details: 'Product added to inventory',
    amount: 550,
  },
]

function initializeDemoData() {
  if (!localStorage.getItem(KEYS.products)) save(KEYS.products, demoProducts)
  if (!localStorage.getItem(KEYS.customers)) save(KEYS.customers, demoCustomers)
  if (!localStorage.getItem(KEYS.history)) save(KEYS.history, demoHistory)
}

function addHistory(action, name, details, amount = 0) {
  const history = read(KEYS.history, [])
  history.unshift({
    dateTime: new Date().toISOString(),
    action,
    name,
    details,
    amount,
  })
  save(KEYS.history, history)
}

function getDashboard() {
  const products = read(KEYS.products, [])
  const customers = read(KEYS.customers, [])
  const history = read(KEYS.history, [])

  const highestCreditCustomer = [...customers]
    .sort((a, b) => b.balance - a.balance)[0] || null

  return {
    productTypes: products.length,
    unitsInStock: products.reduce((sum, p) => sum + Number(p.stock), 0),
    outstandingCredit: customers.reduce((sum, c) => sum + Number(c.balance), 0),
    customerCount: customers.length,
    lowStockCount: products.filter(p => p.stock <= 5).length,
    recordedPurchases: customers.reduce((sum, c) => sum + Number(c.total), 0),
    paymentsReceived: customers.reduce((sum, c) => sum + Number(c.paid), 0),
    highestCreditCustomer,
    recentHistory: history.slice(0, 6),
  }
}

export async function api(path, options = {}) {
  const method = (options.method || 'GET').toUpperCase()
  const body = options.body || {}
  const route = path.split('?')[0]

  // Account registration
  if (route === '/auth/register' && method === 'POST') {
    if (read(KEYS.account)) {
      throw new Error('A demo account already exists in this browser. Please log in.')
    }

    if (!body.owner || !body.shop || !body.username || !body.password) {
      throw new Error('Please complete all registration fields.')
    }

    save(KEYS.account, {
      owner: body.owner,
      shop: body.shop,
      username: body.username,
      password: body.password,
    })

    initializeDemoData()
    return { message: 'Account created successfully.' }
  }

  // Account login
  if (route === '/auth/login' && method === 'POST') {
    const account = read(KEYS.account)

    if (!account) {
      throw new Error('No demo account found. Please create an account first.')
    }

    if (account.username !== body.username || account.password !== body.password) {
      throw new Error('Incorrect username or password.')
    }

    initializeDemoData()

    return {
      owner: account.owner,
      shop: account.shop,
      username: account.username,
    }
  }

  // Dashboard
  if (route === '/dashboard' && method === 'GET') {
    return getDashboard()
  }

  // Low-stock products
  if (route === '/products/low-stock' && method === 'GET') {
    return read(KEYS.products, []).filter(p => p.stock <= 5)
  }

  // Products
  if (route === '/products' && method === 'GET') {
    return read(KEYS.products, [])
  }

  if (route === '/products' && method === 'POST') {
    const products = read(KEYS.products, [])
    const product = {
      id: Math.max(0, ...products.map(p => Number(p.id))) + 1,
      name: body.name.trim(),
      price: Number(body.price),
      stock: Number(body.stock),
    }

    if (!product.name || product.price < 0 || product.stock < 0) {
      throw new Error('Please enter valid product details.')
    }

    products.push(product)
    save(KEYS.products, products)
    addHistory('PRODUCT_ADDED', product.name, 'Product added to inventory', product.price)

    return product
  }

  const productMatch = route.match(/^\/products\/(\d+)$/)

  if (productMatch) {
    const id = Number(productMatch[1])
    const products = read(KEYS.products, [])
    const index = products.findIndex(p => Number(p.id) === id)

    if (index === -1) throw new Error('Product not found.')

    if (method === 'PUT') {
      products[index] = {
        ...products[index],
        name: body.name.trim(),
        price: Number(body.price),
        stock: Number(body.stock),
      }

      save(KEYS.products, products)
      addHistory('PRODUCT_UPDATED', products[index].name, 'Product details updated')
      return products[index]
    }

    if (method === 'DELETE') {
      const removed = products.splice(index, 1)[0]
      save(KEYS.products, products)
      addHistory('PRODUCT_DELETED', removed.name, 'Product removed from inventory')
      return { message: 'Product deleted.' }
    }
  }

  // Customers
  if (route === '/customers' && method === 'GET') {
    return read(KEYS.customers, [])
  }

  if (route === '/customers' && method === 'POST') {
    const customers = read(KEYS.customers, [])
    const name = body.name?.trim()

    if (!name) throw new Error('Please enter a customer name.')

    const customer = {
      id: Math.max(0, ...customers.map(c => Number(c.id))) + 1,
      name,
      total: 0,
      paid: 0,
      balance: 0,
      products: '',
    }

    customers.push(customer)
    save(KEYS.customers, customers)
    addHistory('CUSTOMER_ADDED', name, 'Customer Khata account created')

    return customer
  }

  const customerMatch = route.match(/^\/customers\/(\d+)$/)
  const customerPurchaseMatch = route.match(/^\/customers\/(\d+)\/purchase$/)
  const customerPaymentMatch = route.match(/^\/customers\/(\d+)\/payment$/)

  if (customerMatch || customerPurchaseMatch || customerPaymentMatch) {
    const match = customerMatch || customerPurchaseMatch || customerPaymentMatch
    const id = Number(match[1])
    const customers = read(KEYS.customers, [])
    const customer = customers.find(c => Number(c.id) === id)

    if (!customer) throw new Error('Customer not found.')

    if (customerMatch && method === 'GET') return customer

    // Record a Khata purchase
    if (customerPurchaseMatch && method === 'POST') {
      const products = read(KEYS.products, [])
      const product = products.find(p => Number(p.id) === Number(body.productId))
      const quantity = Number(body.quantity)

      if (!product) throw new Error('Product not found.')
      if (!Number.isInteger(quantity) || quantity < 1) {
        throw new Error('Enter a valid quantity.')
      }
      if (product.stock < quantity) {
        throw new Error('Not enough stock available.')
      }

      const amount = product.price * quantity
      product.stock -= quantity
      customer.total += amount
      customer.balance += amount
      customer.products = customer.products
        ? `${customer.products}, ${product.name} × ${quantity}`
        : `${product.name} × ${quantity}`

      save(KEYS.products, products)
      save(KEYS.customers, customers)
      addHistory('PURCHASE', customer.name, `${product.name} × ${quantity}`, amount)

      return customer
    }

    // Record a customer payment
    if (customerPaymentMatch && method === 'POST') {
      const amount = Number(body.amount)

      if (!Number.isFinite(amount) || amount <= 0) {
        throw new Error('Enter a valid payment amount.')
      }
      if (amount > customer.balance) {
        throw new Error('Payment cannot exceed the outstanding balance.')
      }

      customer.paid += amount
      customer.balance -= amount

      save(KEYS.customers, customers)
      addHistory('PAYMENT', customer.name, 'Payment received', amount)

      return customer
    }
  }

  // Activity history
  if (route === '/history' && method === 'GET') {
    return read(KEYS.history, [])
  }

  throw new Error(`Demo mode: unsupported request ${method} ${route}`)
}
