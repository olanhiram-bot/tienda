import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import type { Producto } from '../types'
import ProductoCard from './ProductoCard.vue'

const base: Producto = {
  id: 1,
  nombre: 'Teclado Mecanico 75%',
  descripcion: 'Switches lineales, hot-swap.',
  precio: 145000,
  stock: 8,
  activo: true,
  creadoEn: '2026-01-01T00:00:00Z',
  actualizadoEn: '2026-01-01T00:00:00Z',
}

function montar(producto: Producto, esAdmin = false) {
  return mount(ProductoCard, { props: { producto, esAdmin } })
}

describe('ProductoCard', () => {
  it('muestra nombre, categoria y precio', () => {
    const wrapper = montar({ ...base, categoriaNombre: 'Teclados' })
    const texto = wrapper.text()

    expect(texto).toContain('Teclado Mecanico 75%')
    expect(texto).toContain('Teclados')
    expect(texto).toContain('145.000')
  })

  it('avisa cuando no hay stock', () => {
    expect(montar({ ...base, stock: 0 }).text()).toContain('Sin stock')
    expect(montar(base).text()).toContain('8 en stock')
  })

  it('marca los productos inactivos', () => {
    expect(montar({ ...base, activo: false }).text()).toContain('Inactivo')
  })

  it('no muestra acciones de administracion a un usuario comun', () => {
    const texto = montar(base, false).text()

    expect(texto).not.toContain('Editar')
    expect(texto).not.toContain('Borrar')
  })

  it('emite editar y eliminar para un administrador', async () => {
    const wrapper = montar(base, true)
    const botones = wrapper.findAll('button')

    await botones[0].trigger('click')
    await botones[1].trigger('click')

    expect(wrapper.emitted('editar')?.[0]).toEqual([base])
    expect(wrapper.emitted('eliminar')?.[0]).toEqual([base])
  })

  it('muestra la imagen cuando el producto tiene una', () => {
    const wrapper = montar({ ...base, imagenUrl: '/uploads/foto.png' })
    const img = wrapper.find('img')

    expect(img.exists()).toBe(true)
    expect(img.attributes('src')).toBe('/uploads/foto.png')
  })

  it('muestra un marcador cuando no hay imagen', () => {
    expect(montar(base).find('img').exists()).toBe(false)
  })
})
