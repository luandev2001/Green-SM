import React from 'react';
import ReactTestRenderer from 'react-test-renderer';
import App from '../App';

test('renders the driver application foundation', async () => {
  await ReactTestRenderer.act(() => {
    ReactTestRenderer.create(<App />);
  });
});
