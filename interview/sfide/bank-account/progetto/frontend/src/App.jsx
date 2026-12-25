import { useCallback, useState } from 'react'
import { api } from './api'
import { CashMachine } from './CashMachine'
import { money } from './format'
import { Movements } from './Movements'
import { Payment } from './Payment'
import { Problem } from './Problem'
import { StandingOrders } from './StandingOrders'
import { useBackend } from './useBackend'

export function App() {
  const [chosen, setChosen] = useState(null)
  const load = useCallback(async () => {
    const accounts = await api.accounts()
    const account = accounts.find(({ id }) => id === chosen) ?? accounts[0]
    const [movements, doublePayments, standingOrders] = await Promise.all([
      api.movements(account.id),
      api.doublePayments(account.id),
      api.standingOrders(account.id),
    ])
    return { accounts, account, movements, doublePayments, standingOrders }
  }, [chosen])
  const { data, error, reload, run } = useBackend(load)
  const account = data?.account

  return (
    <>
      <header>
        <h1>Bank Account</h1>
        {data && (
          <select
            aria-label="Account"
            value={account.id}
            onChange={(e) => setChosen(Number(e.target.value))}
          >
            {data.accounts.map(({ id, name }) => (
              <option key={id} value={id}>
                {name}
              </option>
            ))}
          </select>
        )}
      </header>
      <Problem error={error} onReload={reload} />

      {data && (
        <main>
          <p className="balance">
            <strong>{money(account.balance)}</strong>
            <br />
            Spent this month: {money(account.spentThisMonth)} of {money(account.monthlyLimit)}
          </p>
          <div className="columns">
            <Payment onPay={(payment) => run(() => api.pay(account.id, payment))} />
            <CashMachine onWithdraw={(amount) => run(() => api.withdraw(account.id, amount))} />
          </div>
          <Movements movements={data.movements} doublePayments={data.doublePayments} />
          <StandingOrders
            orders={data.standingOrders}
            onAdd={(order) => run(() => api.addStandingOrder(account.id, order))}
          />
        </main>
      )}
    </>
  )
}
