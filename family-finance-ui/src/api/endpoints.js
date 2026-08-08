import client from "./client";

// ---------- Auth Service ----------
export const authApi = {
  login: (payload) => client.post("/api/auth/login", payload),
  register: (payload) => client.post("/api/auth/register", payload),
};

// ---------- Family Service ----------
export const familyApi = {
  list: () => client.get("/api/family/members"),
  get: (id) => client.get(`/api/family/members/${id}`),
  create: (payload) => client.post("/api/family/members", payload),
  update: (id, payload) => client.put(`/api/family/members/${id}`, payload),
};

// ---------- Transaction Service ----------
export const transactionApi = {
  listIncome: () => client.get("/api/transaction/income"),
  listExpense: () => client.get("/api/transaction/expense"),
  addIncome: (payload) => client.post("/api/transaction/income", payload),
  addExpense: (payload) => client.post("/api/transaction/expense", payload),
};

// ---------- Finance Service (savings & pawn-gold) ----------
export const financeApi = {
  addSaving: (payload) => client.post("/api/finance/saving", payload),
  addPawnGold: (payload) => client.post("/api/finance/pawn-gold", payload),
  listSavings: (familyId) => client.get("/api/finance/saving", { params: { familyId } }),
  listPawnGold: (familyId) => client.get("/api/finance/pawn-gold", { params: { familyId } }),
  summary: (familyId) => client.get("/api/finance/summary", { params: { familyId } }),
};

// ---------- Loan Service ----------
export const loanApi = {
  create: (payload) => client.post("/api/finance/loans", payload),
  list: (familyId) => client.get("/api/finance/loans", { params: { familyId } }),
  get: (id) => client.get(`/api/finance/loans/${id}`),
  pay: (id, amount) => client.post(`/api/finance/loans/${id}/payments`, { amount }),
  payments: (id) => client.get(`/api/finance/loans/${id}/payments`),
  summary: (familyId) => client.get("/api/finance/loans/summary", { params: { familyId } }),
};

// ---------- Report Service ----------
export const reportApi = {
  dashboard: (familyId) => client.get("/api/report/dashboard", { params: { familyId } }),
  monthlyReport: (familyId) => client.get("/api/report/monthly-report", { params: { familyId } }),
};
