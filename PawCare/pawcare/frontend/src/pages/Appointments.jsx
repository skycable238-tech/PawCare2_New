import { useState } from 'react'
import { api } from '../api'
import { Field, Messages, Table, useAction, useData } from '../ui'

export default function Appointments({ user }) {
  const [appointments, reload] = useData('appointments')
  const [pets] = useData('pets')
  const [services] = useData('services')
  const [vets] = useData('vets')
  const [form, set] = useState({})
  const [state, run] = useAction()
  const [version, setVersion] = useState(0)
  const canBook = user.role !== 'VET'

  const ready = form.vetId && form.serviceId && form.date
  const query = ready && new URLSearchParams({
    vetId: form.vetId, serviceId: form.serviceId, date: form.date, ignoreId: form.id || '', v: version,
  })
  const [slots, , slotError] = useData(ready ? `slots?${query}` : null)
  const input = { form, set, errors: state.fields }

  function changed() {
    reload()
    setVersion((v) => v + 1)
  }

  async function save(e) {
    e.preventDefault()
    const done = await run(
      () => api(form.id ? `appointments/${form.id}` : 'appointments', form.id ? 'PUT' : 'POST', form),
      form.id ? 'Appointment rescheduled.' : 'Appointment booked and confirmed.')
    if (done) { set({}); changed() }
  }

  async function act(question, path, method, body, ok) {
    if (!window.confirm(question)) return
    if (await run(() => api(path, method, body), ok)) changed()
  }

  function actions(a) {
    const path = `appointments/${a.id}`
    if (a.status === 'CANCELLED' && user.role === 'ADMIN') {
      return <button className="plain" onClick={() => act('Delete this record permanently?', path, 'DELETE', undefined, 'Appointment deleted.')}>Delete</button>
    }
    if (a.status !== 'CONFIRMED' || !canBook) return null
    return (
      <>
        <button className="plain" onClick={() => { set(a); window.scrollTo(0, 0) }}>Reschedule</button>
        <button className="plain" onClick={() => act('Cancel this appointment?', `${path}/cancel`, 'POST', undefined, 'Appointment cancelled.')}>Cancel</button>
        {user.role === 'ADMIN' && (
          <>
            <button className="plain" onClick={() => act('Mark as completed?', `${path}/status`, 'POST', { status: 'COMPLETED' }, 'Marked as completed.')}>Completed</button>
            <button className="plain" onClick={() => act('Mark as no-show?', `${path}/status`, 'POST', { status: 'NO_SHOW' }, 'Marked as no-show.')}>No-show</button>
          </>
        )}
      </>
    )
  }

  return (
    <>
      <h1>{user.role === 'VET' ? 'My schedule' : 'Appointments'}</h1>
      <Messages state={state} />
      {canBook && (
        <form className="card grid" onSubmit={save} noValidate>
          <h2>{form.id ? `Reschedule ${form.petName}` : 'Book an appointment'}</h2>
          <Field label="1. Pet" name="petId" disabled={!!form.id} {...input}
            options={pets.filter((p) => !p.archived || p.id === form.petId).map((p) => ({ value: p.id, label: `${p.name} (${p.ownerName})` }))} />
          <Field label="2. Service" name="serviceId" disabled={!!form.id} {...input}
            options={services.filter((s) => s.active).map((s) => ({ value: s.id, label: `${s.name} · ${s.durationMinutes} min · ₱${s.price}` }))} />
          <Field label="3. Veterinarian" name="vetId" {...input} options={vets.map((v) => ({ value: v.id, label: v.fullName }))} />
          <Field label="Date" name="date" type="date" {...input} />
          <Field label="4. Time slot" name="time" type="time" step="900" options={slots} datalist="free-time-slots"
            min={slots[0] || undefined} max={slots.at(-1) || undefined} {...input} />
          <Field label="Reason (optional)" name="reason" maxLength={300} {...input} />
          {ready && !slots.length && <p className="empty">{slotError || 'No free slots on this date. Try another date or vet.'}</p>}
          <div>
            <button disabled={state.busy}>{form.id ? 'Save new schedule' : '5. Confirm booking'}</button>
            {form.id && <button type="button" className="plain" onClick={() => set({})}>Stop rescheduling</button>}
          </div>
        </form>
      )}
      <Table
        head={['Date', 'Time', 'Pet', 'Owner', 'Service', 'Vet', 'Reason', 'Status', '']}
        empty="No appointments yet."
        rows={appointments.map((a) => ({
          key: a.id,
          cells: [a.date, a.time, a.petName, a.ownerName, a.serviceName, a.vetName, a.reason,
            <span className={`tag ${a.status}`}>{a.status.replace('_', '-')}</span>, actions(a)],
        }))}
      />
    </>
  )
}
