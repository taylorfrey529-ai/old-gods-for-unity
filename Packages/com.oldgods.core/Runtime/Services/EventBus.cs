using System;
using System.Collections.Generic;

namespace OldGods.Core
{
    public sealed class EventBus : RuntimeService
    {
        private readonly Dictionary<Type, List<Delegate>> handlers = new Dictionary<Type, List<Delegate>>();

        public override string Name => "Event Bus";

        public IDisposable Subscribe<T>(Action<T> handler)
        {
            if (handler == null)
                throw new ArgumentNullException(nameof(handler));

            Type eventType = typeof(T);
            if (!handlers.TryGetValue(eventType, out List<Delegate> list))
            {
                list = new List<Delegate>();
                handlers.Add(eventType, list);
            }

            list.Add(handler);
            return new Subscription(() => Unsubscribe(handler));
        }

        public void Publish<T>(T message)
        {
            if (!handlers.TryGetValue(typeof(T), out List<Delegate> list))
                return;

            Delegate[] snapshot = list.ToArray();
            for (int i = 0; i < snapshot.Length; i++)
                ((Action<T>)snapshot[i]).Invoke(message);
        }

        public void Unsubscribe<T>(Action<T> handler)
        {
            if (handler == null)
                return;
            if (handlers.TryGetValue(typeof(T), out List<Delegate> list))
                list.Remove(handler);
        }

        protected override void OnInitialize() { }
        protected override void OnShutdown() => handlers.Clear();

        private sealed class Subscription : IDisposable
        {
            private Action dispose;

            public Subscription(Action disposeAction) => dispose = disposeAction;

            public void Dispose()
            {
                Action action = dispose;
                dispose = null;
                action?.Invoke();
            }
        }
    }
}

