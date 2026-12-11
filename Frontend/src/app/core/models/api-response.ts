export interface ApiResponse<T> {
  code: string;
  message: string;
  timestamp: string;
  traceId: string;
  data: T;
}

export interface Session {
  token: string;
  username: string;
  role: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  expiresInMinutes: number;
  username: string;
  role: string;
}

export interface MenuOption {
  id: number;
  label: string;
  route: string;
  icon: string;
  displayOrder: number;
}

export interface UserItem {
  id: number;
  username: string;
  email: string;
  role: string;
  status: string;
}

export interface ClientItem {
  id: number;
  name: string;
  lastName: string;
  identification: string;
  email: string;
  phoneNumber: string;
  address: string;
  referenceAddress: string;
  status: string;
  userId: number | null;
}

export interface CashItem {
  id: number;
  description: string;
  active: boolean;
}

export interface CashAssignmentItem {
  userId: number;
  cashId: number;
  active: boolean;
  sessionActive: boolean;
  sessionStartedAt: string | null;
}

export interface ServiceItem {
  id: number;
  name: string;
  description: string;
  speedMbps: number;
  price: number;
  active: boolean;
}

export interface ContractItem {
  id: number;
  startAt: string;
  endAt: string | null;
  serviceId: number;
  status: string;
  clientId: number;
  paymentMethodId: number;
}

export interface PaymentItem {
  id: number;
  paidAt: string;
  amount: number;
  clientId: number;
  contractId: number;
}

export interface TurnItem {
  id: number;
  description: string;
  attentionTypeId: number;
  status: string | null;
  attentionId: number | null;
  cashId: number | null;
  clientId: number | null;
}

export interface CashIndicator {
  id: number;
  description: string;
  cashiers: number;
  operatedBy: string | null;
  turns: number;
  attended: number;
}

export interface CashierIndicator {
  username: string;
  status: string;
  cashes: string;
  operating: boolean;
  logins: number;
}

export interface GestorIndicator {
  username: string;
  status: string;
  turnsAssigned: number;
  usersCreated: number;
  logins: number;
}

export interface DashboardItem {
  activeSessions: number;
  inactiveSessions: number;
  blockedUsers: number;
  pendingUsers: number;
  inactiveUsers: number;
  cashes: number;
  cashiers: number;
  gestores: number;
  turnsInRange: number;
  attendedInRange: number;
  cashDetail: CashIndicator[];
  cashierDetail: CashierIndicator[];
  gestorDetail: GestorIndicator[];
}

export interface HomeSummary {
  user: UserItem;
  turnsToday: number;
  pendingUsers: UserItem[];
  requested: TurnItem[];
  inProgress: TurnItem[];
  finished: TurnItem[];
  needsContractTurn: boolean;
}

export interface PaymentMethodItem {
  id: number;
  description: string;
  active: boolean;
}

export interface BulkResult {
  created: number;
  errors: { row: number; message: string }[];
}
