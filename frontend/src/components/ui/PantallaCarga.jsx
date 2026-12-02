import Spinner from './Spinner.jsx'

export default function PantallaCarga({ texto }) {
  return (
    <div className="flex min-h-[50vh] items-center justify-center">
      <Spinner texto={texto} />
    </div>
  )
}
