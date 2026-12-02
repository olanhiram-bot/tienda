import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import Paginacion from './Paginacion.vue'

function montar(pagina: number, totalPaginas: number, totalElementos = 100) {
  return mount(Paginacion, {
    props: { pagina, totalPaginas, totalElementos },
  })
}

describe('Paginacion', () => {
  it('no se muestra con una sola pagina', () => {
    const wrapper = montar(0, 1)
    expect(wrapper.find('nav').exists()).toBe(false)
  })

  it('muestra todos los numeros cuando hay pocas paginas', () => {
    const wrapper = montar(0, 4)
    const botones = wrapper.findAll('button').map((b) => b.text())

    expect(botones).toEqual(['←', '1', '2', '3', '4', '→'])
  })

  it('usa elipsis cuando hay muchas paginas', () => {
    const wrapper = montar(10, 20)
    const texto = wrapper.text()

    expect(texto).toContain('…')
    expect(wrapper.findAll('button').map((b) => b.text())).toContain('11')
  })

  it('emite la pagina elegida', async () => {
    const wrapper = montar(0, 4)
    const botones = wrapper.findAll('button')

    await botones[2].trigger('click')

    expect(wrapper.emitted('cambiar')).toEqual([[1]])
  })

  it('deshabilita anterior en la primera pagina y siguiente en la ultima', () => {
    const primera = montar(0, 4)
    const ultima = montar(3, 4)

    expect(primera.findAll('button')[0].attributes('disabled')).toBeDefined()
    expect(ultima.findAll('button')[5].attributes('disabled')).toBeDefined()
  })

  it('no emite al hacer clic en la pagina actual', async () => {
    const wrapper = montar(2, 4)
    const actual = wrapper.findAll('button').find((b) => b.text() === '3')

    await actual!.trigger('click')

    expect(wrapper.emitted('cambiar')).toBeUndefined()
  })

  it('informa la cantidad de resultados', () => {
    expect(montar(0, 3, 1).text()).toContain('1 resultado')
    expect(montar(0, 3, 7).text()).toContain('7 resultados')
  })
})
