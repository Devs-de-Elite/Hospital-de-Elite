import { useCallback, useEffect, useRef, useState } from 'react'

export function useDados(fontes, deps = []) {
  const vazio = Object.fromEntries(Object.keys(fontes).map((k) => [k, []]))
  const [estado, setEstado] = useState({ dados: vazio, carregando: true, erro: null })
  const pedido = useRef(0)

  const recarregar = useCallback(async () => {
    const meu = ++pedido.current
    setEstado((e) => ({ ...e, carregando: true }))
    try {
      const pares = await Promise.all(Object.entries(fontes).map(async ([k, f]) => [k, await f()]))
      if (meu === pedido.current) setEstado({ dados: Object.fromEntries(pares), carregando: false, erro: null })
    } catch (erro) {
      if (meu === pedido.current) setEstado((e) => ({ ...e, carregando: false, erro }))
    }
  }, deps)

  useEffect(() => { recarregar() }, [recarregar])
  return { ...estado, recarregar }
}
