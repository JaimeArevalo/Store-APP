import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import PurchaseForm from './PurchaseForm.vue'

describe('PurchaseForm', () => {
  it('validates minimum quantity', async () => {
    const wrapper = mount(PurchaseForm, { props: { maxQuantity: 10 } })
    const input = wrapper.find('input[type="number"]')
    await input.setValue(0)
    await wrapper.find('form').trigger('submit.prevent')
    expect(wrapper.text()).toContain('al menos 1')
  })

  it('validates maximum quantity (stock)', async () => {
    const wrapper = mount(PurchaseForm, { props: { maxQuantity: 5 } })
    const input = wrapper.find('input[type="number"]')
    await input.setValue(10)
    await wrapper.find('form').trigger('submit.prevent')
    expect(wrapper.text()).toContain('Stock insuficiente')
  })

  it('disables submit when loading', () => {
    const wrapper = mount(PurchaseForm, {
      props: { maxQuantity: 10, loading: true },
    })
    const button = wrapper.find('button[type="submit"]')
    expect(button.attributes('disabled')).toBeDefined()
  })

  it('emits submit with quantity on valid submit', async () => {
    const wrapper = mount(PurchaseForm, { props: { maxQuantity: 10 } })
    await wrapper.find('input').setValue(3)
    await wrapper.find('form').trigger('submit.prevent')
    expect(wrapper.emitted('submit')).toEqual([[3]])
  })
})
