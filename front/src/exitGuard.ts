type ExitGuard = (proceed: () => void) => void

let activeGuard: ExitGuard | null = null

export function setExitGuard(guard: ExitGuard) {
  activeGuard = guard
  return () => {
    if (activeGuard === guard) activeGuard = null
  }
}

export function requestExit(proceed: () => void) {
  if (activeGuard) activeGuard(proceed)
  else proceed()
}
