import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { debounce, formatearFecha, formatearPrecio } from './format'

describe('formatearPrecio', () => {
  it('devuelve un importe en pesos con dos decimales', () => {
    const texto = formatearPrecio(189900)

    expect(texto).toContain('189.900')
    expect(texto).toMatch(/\$\s?189\.900,00/)
  })

  it('mantiene los centavos', () => {
    expect(formatearPrecio(45000.5)).toContain('45.000,50')
  })

  it('acepta cero', () => {
    expect(formatearPrecio(0)).toContain('0,00')
  })
})

describe('formatearFecha', () => {
  it('convierte una fecha ISO en un texto corto', () => {
    const texto = formatearFecha('2026-03-15T12:00:00Z')

    expect(texto).toContain('2026')
    expect(texto).not.toContain('T12:00')
  })

  it('devuelve un guion si la fecha no es valida', () => {
    expect(formatearFecha('no-es-una-fecha')).toBe('—')
  })
})

describe('debounce', () => {
  beforeEach(() => {
    vi.useFakeTimers()
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('llama una sola vez con los ultimos argumentos', () => {
    const fn = vi.fn()
    const diferido = debounce(fn, 300)

    diferido('a')
    diferido('b')
    diferido('c')

    expect(fn).not.toHaveBeenCalled()

    vi.advanceTimersByTime(300)

    expect(fn).toHaveBeenCalledTimes(1)
    expect(fn).toHaveBeenCalledWith('c')
  })

  it('no dispara si no pasa el tiempo', () => {
    const fn = vi.fn()
    const diferido = debounce(fn, 300)

    diferido()
    vi.advanceTimersByTime(299)

    expect(fn).not.toHaveBeenCalled()
  })
})
