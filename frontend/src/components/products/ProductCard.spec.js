import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import ProductCard from './ProductCard.vue'

describe('ProductCard', () => {
  it('renders name, SKU, price correctly', () => {
    const product = {
      id: '1',
      attributes: {
        sku: 'SKU-001',
        name: 'Producto Test',
        price: 99.99,
        status: 'ACTIVE',
      },
    }
    const wrapper = mount(ProductCard, { props: { product } })
    expect(wrapper.text()).toContain('Producto Test')
    expect(wrapper.text()).toContain('SKU-001')
    expect(wrapper.text()).toContain('99.99')
  })

  it('shows correct badge for ACTIVE', () => {
    const product = { attributes: { status: 'ACTIVE' } }
    const wrapper = mount(ProductCard, { props: { product } })
    expect(wrapper.text()).toContain('Activo')
  })

  it('shows correct badge for INACTIVE', () => {
    const product = { attributes: { status: 'INACTIVE' } }
    const wrapper = mount(ProductCard, { props: { product } })
    expect(wrapper.text()).toContain('Inactivo')
  })

  it('emits click event when clicked', async () => {
    const product = { id: '1', attributes: {} }
    const wrapper = mount(ProductCard, { props: { product } })
    await wrapper.trigger('click')
    expect(wrapper.emitted('click')).toBeTruthy()
    expect(wrapper.emitted('click')[0]).toEqual([product])
  })
})
